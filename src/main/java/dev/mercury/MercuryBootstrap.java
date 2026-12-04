package dev.mercury;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Loader-agnostic bootstrap that stages WineMetalGL's native arm64 macOS libraries
 * and configures LWJGL before OpenGL, GLFW, or SDL3 initialize.
 *
 * Uses only standard JDK APIs so a single JAR works cleanly across Fabric and NeoForge.
 */
public final class MercuryBootstrap {
    private static final String LOG_PREFIX = "[Mercury] ";
    private static final int MIN_MACOS_MAJOR = 15;

    private static final String RESOURCE_BASE = "natives/macos-arm64/";
    private static final String FINGERPRINT_RESOURCE = RESOURCE_BASE + "fingerprint.txt";

    private static final String LIB_CORE = "libwinemetalgl.dylib";
    private static final String LIB_HOST = "libwmglhost.dylib";
    private static final String LIB_GLFW = "libglfw.dylib";
    private static final String LIB_GLFW_REAL = "libglfw-real.dylib";
    private static final String LIB_SDL3 = "libSDL3.dylib";
    private static final String LIB_SDL3_REAL = "libSDL3-real.dylib";

    private static final String PROP_OPENGL = "org.lwjgl.opengl.libname";
    private static final String PROP_GLFW = "org.lwjgl.glfw.libname";
    private static final String PROP_SDL = "org.lwjgl.sdl.libname";

    private static final Set<PosixFilePermission> EXECUTABLE_PERMS =
        PosixFilePermissions.fromString("rwxr-xr-x");

    private static final long PRUNE_GRACE_SECONDS = 60L;
    private static final Pattern MANAGED_CACHE_DIR_PATTERN =
        Pattern.compile("^(?:[0-9a-f]{16}|dev)(?:-custom-[0-9a-f]{12})?$");

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    private MercuryBootstrap() {
    }

    public static boolean isInitialized() {
        return INITIALIZED.get();
    }

    public static boolean isSupportedHost() {
        return isSupportedPlatform() && !isDisabledByEnv();
    }

    public static boolean hasWindowingBackend() {
        return hasClasspathResource("org/lwjgl/glfw/GLFW.class")
            || hasClasspathResource("org/lwjgl/sdl/SDLVideo.class");
    }

    public static void initialize(String loaderName, Path fallbackCacheDir) {
        if (!INITIALIZED.compareAndSet(false, true)) {
            return;
        }

        if (!isSupportedPlatform()) {
            return;
        }

        if (isDisabledByEnv()) {
            log("Disabled via environment variable; using Apple OpenGL.");
            return;
        }

        if (hasManualLwjglOverride()) {
            log("Existing org.lwjgl.*.libname JVM arguments detected; skipping automatic setup.");
            return;
        }

        boolean useGlfw = hasClasspathResource("org/lwjgl/glfw/GLFW.class");
        boolean useSdl3 = hasClasspathResource("org/lwjgl/sdl/SDLVideo.class");
        if (!useGlfw && !useSdl3) {
            warn("Neither LWJGL GLFW nor LWJGL SDL3 found on classpath; skipping.");
            return;
        }

        Path cacheDir;
        try {
            cacheDir = stageLibraries(useGlfw, useSdl3, fallbackCacheDir);
        } catch (IOException e) {
            warn("Failed to stage native libraries, falling back to Apple OpenGL: " + e.getMessage());
            return;
        }

        Path hostLib = cacheDir.resolve(LIB_HOST).toAbsolutePath();

        // Probe libwmglhost.dylib before configuring LWJGL. It has no static initializers or
        // Metal dependencies, so this safely verifies whether the current JVM permits loading
        // ad-hoc-signed dylibs (Mojang's Java runtime or Azul Zulu).
        try {
            System.load(hostLib.toString());
        } catch (UnsatisfiedLinkError e) {
            warn("Current Java runtime blocked loading native libraries (" + e.getMessage() + ").");
            warn("Falling back to Apple OpenGL. Use Mojang's Java runtime or Azul Zulu to enable Mercury.");
            return;
        }

        applyLwjglLibrary(PROP_OPENGL, "OPENGL_LIBRARY_NAME", hostLib.toString());
        if (useGlfw) {
            applyLwjglLibrary(PROP_GLFW, "GLFW_LIBRARY_NAME", cacheDir.resolve(LIB_GLFW).toAbsolutePath().toString());
        }
        if (useSdl3) {
            applyLwjglLibrary(PROP_SDL, "SDL_LIBRARY_NAME", cacheDir.resolve(LIB_SDL3).toAbsolutePath().toString());
        }

        String backendDesc = (useGlfw && useSdl3) ? "GLFW + SDL3" : (useSdl3 ? "SDL3" : "GLFW");
        log("Enabled OpenGL 4.6 over Metal via WineMetalGL (" + loaderName + ", " + backendDesc + ") from " + cacheDir);
    }

    private static boolean isDisabledByEnv() {
        for (String name : new String[]{"MERCURY_DISABLE", "WINEMETALGL_DISABLE"}) {
            String value = System.getenv(name);
            if ("1".equals(value) || "true".equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    private static void applyLwjglLibrary(String propertyName, String configFieldName, String libraryPath) {
        System.setProperty(propertyName, libraryPath);
        Class<?> configClass = findClass("org.lwjgl.system.Configuration");
        if (configClass == null) {
            return;
        }
        try {
            Object option = configClass.getField(configFieldName).get(null);
            if (option != null) {
                configClass.getMethod("set", Object.class).invoke(option, libraryPath);
            }
        } catch (NoSuchFieldException ignored) {
            // Older LWJGL versions (e.g. 3.3.x) won't have SDL_LIBRARY_NAME; System.setProperty suffices.
        } catch (ReflectiveOperationException e) {
            warn("Could not update LWJGL Configuration." + configFieldName + ": " + e.getMessage());
        }
    }

    public static Class<?> findClass(String className) {
        ClassLoader[] loaders = new ClassLoader[]{
            MercuryBootstrap.class.getClassLoader(),
            Thread.currentThread().getContextClassLoader(),
            ClassLoader.getSystemClassLoader()
        };
        for (ClassLoader loader : loaders) {
            if (loader == null) {
                continue;
            }
            try {
                return Class.forName(className, true, loader);
            } catch (ClassNotFoundException ignored) {
            }
        }
        return null;
    }

    private static boolean isSupportedPlatform() {
        String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (!osName.contains("mac")) {
            return false;
        }

        String osArch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        if (!"aarch64".equals(osArch) && !"arm64".equals(osArch)) {
            log("Skipping on non-Apple-Silicon architecture (" + osArch + ").");
            return false;
        }

        int macOsMajor = parseMajorVersion(System.getProperty("os.version", ""));
        if (macOsMajor > 0 && macOsMajor < MIN_MACOS_MAJOR) {
            warn("macOS " + System.getProperty("os.version") + " detected; Mercury requires macOS " + MIN_MACOS_MAJOR + "+.");
            return false;
        }

        return true;
    }

    private static int parseMajorVersion(String version) {
        if (version == null || version.isEmpty()) {
            return -1;
        }
        int dot = version.indexOf('.');
        String majorPart = dot >= 0 ? version.substring(0, dot) : version;
        try {
            return Integer.parseInt(majorPart.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static boolean hasManualLwjglOverride() {
        return isNonBlank(System.getProperty(PROP_OPENGL))
            || isNonBlank(System.getProperty(PROP_GLFW))
            || isNonBlank(System.getProperty(PROP_SDL));
    }

    private static boolean isNonBlank(String value) {
        return value != null && !value.isBlank();
    }

    private static boolean hasClasspathResource(String resourcePath) {
        ClassLoader[] loaders = new ClassLoader[]{
            MercuryBootstrap.class.getClassLoader(),
            Thread.currentThread().getContextClassLoader(),
            ClassLoader.getSystemClassLoader()
        };
        for (ClassLoader loader : loaders) {
            if (loader != null && loader.getResource(resourcePath) != null) {
                return true;
            }
        }
        return false;
    }

    private static Path stageLibraries(boolean useGlfw, boolean useSdl3, Path fallbackCacheDir) throws IOException {
        String fingerprint = readFingerprint();
        Path cacheRoot = resolveCacheRoot(fallbackCacheDir);
        Path cacheDir = cacheRoot.resolve(fingerprint);
        Files.createDirectories(cacheDir);

        extractResourceIfNeeded(RESOURCE_BASE + LIB_HOST, cacheDir.resolve(LIB_HOST));
        if (useGlfw) {
            extractResourceIfNeeded(RESOURCE_BASE + LIB_GLFW_REAL, cacheDir.resolve(LIB_GLFW_REAL));
            extractResourceIfNeeded(RESOURCE_BASE + LIB_GLFW, cacheDir.resolve(LIB_GLFW));
        }
        if (useSdl3) {
            extractResourceIfNeeded(RESOURCE_BASE + LIB_SDL3_REAL, cacheDir.resolve(LIB_SDL3_REAL));
            extractResourceIfNeeded(RESOURCE_BASE + LIB_SDL3, cacheDir.resolve(LIB_SDL3));
        }

        if (isNonBlank(System.getenv("WMGLHOST_CORE"))) {
            log("Using WMGLHOST_CORE override: " + System.getenv("WMGLHOST_CORE"));
        } else {
            extractResourceIfNeeded(RESOURCE_BASE + LIB_CORE, cacheDir.resolve(LIB_CORE));
        }

        try {
            Files.setLastModifiedTime(cacheDir, FileTime.from(Instant.now()));
        } catch (IOException ignored) {
        }

        pruneOldCacheDirs(cacheRoot, fingerprint);
        return cacheDir;
    }

    private static void pruneOldCacheDirs(Path cacheRoot, String activeDirName) {
        Instant cutoff = Instant.now().minusSeconds(PRUNE_GRACE_SECONDS);
        List<Path> candidates;
        try (Stream<Path> entries = Files.list(cacheRoot)) {
            candidates = entries.collect(Collectors.toList());
        } catch (IOException e) {
            return;
        }

        int pruned = 0;
        for (Path entry : candidates) {
            if (Files.isSymbolicLink(entry) || !Files.isDirectory(entry)) {
                continue;
            }
            String name = entry.getFileName().toString();
            if (name.equals(activeDirName) || !MANAGED_CACHE_DIR_PATTERN.matcher(name).matches()) {
                continue;
            }
            try {
                Instant mtime = Files.getLastModifiedTime(entry).toInstant();
                if (!mtime.isBefore(cutoff)) {
                    continue;
                }
                deleteRecursively(entry);
                pruned++;
            } catch (IOException ignored) {
                // Best-effort cleanup; never fail startup.
            }
        }
        if (pruned > 0) {
            log("Pruned " + pruned + " old native cache " + (pruned == 1 ? "directory" : "directories") + ".");
        }
    }

    private static void deleteRecursively(Path root) throws IOException {
        List<Path> paths;
        try (Stream<Path> walk = Files.walk(root)) {
            paths = walk.sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        }
        for (Path p : paths) {
            Files.deleteIfExists(p);
        }
    }

    private static Path resolveCacheRoot(Path fallbackCacheDir) {
        String userHome = System.getProperty("user.home");
        if (isNonBlank(userHome)) {
            Path homeCache = Path.of(userHome, "Library", "Caches", "Mercury");
            try {
                Files.createDirectories(homeCache);
                return homeCache;
            } catch (IOException ignored) {
                // Fall back below.
            }
        }
        return fallbackCacheDir != null ? fallbackCacheDir : Path.of(".mercury-cache");
    }

    private static String readFingerprint() {
        try (InputStream in = openResource(FINGERPRINT_RESOURCE)) {
            if (in != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    String line = reader.readLine();
                    if (isNonBlank(line)) {
                        return line.trim();
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return "dev";
    }

    private static void extractResourceIfNeeded(String resourcePath, Path destination) throws IOException {
        if (Files.isRegularFile(destination) && Files.size(destination) > 0) {
            return;
        }

        try (InputStream in = openResource(resourcePath)) {
            if (in == null) {
                throw new IOException("Missing bundled native resource: " + resourcePath);
            }
            Path tmp = destination.resolveSibling(destination.getFileName() + "." + ProcessHandle.current().pid() + ".tmp");
            try {
                Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
                setExecutable(tmp);
                try {
                    Files.move(tmp, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException atomicUnsupported) {
                    Files.move(tmp, destination, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(tmp);
            }
        }
    }

    private static void setExecutable(Path path) {
        try {
            Files.setPosixFilePermissions(path, EXECUTABLE_PERMS);
        } catch (IOException | UnsupportedOperationException ignored) {
        }
    }

    private static InputStream openResource(String resourcePath) {
        ClassLoader cl = MercuryBootstrap.class.getClassLoader();
        return cl != null ? cl.getResourceAsStream(resourcePath) : ClassLoader.getSystemResourceAsStream(resourcePath);
    }

    private static void log(String msg) {
        if (!logViaSlf4j("info", LOG_PREFIX + msg)) {
            System.out.println(LOG_PREFIX + msg);
        }
    }

    public static void warn(String msg) {
        if (!logViaSlf4j("warn", LOG_PREFIX + msg)) {
            System.err.println(LOG_PREFIX + "WARN: " + msg);
        }
    }

    private static boolean logViaSlf4j(String level, String msg) {
        try {
            Class<?> factory = findClass("org.slf4j.LoggerFactory");
            Class<?> loggerClass = findClass("org.slf4j.Logger");
            if (factory == null || loggerClass == null) {
                return false;
            }
            Object logger = factory.getMethod("getLogger", String.class).invoke(null, "Mercury");
            loggerClass.getMethod(level, String.class).invoke(logger, msg);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
