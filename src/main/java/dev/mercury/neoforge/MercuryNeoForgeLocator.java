package dev.mercury.neoforge;

import dev.mercury.MercuryBootstrap;
import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFileCandidateLocator;
import net.neoforged.neoforgespi.locating.IncompatibleFileReporting;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/**
 * Registers Mercury's metadata-only sub-JAR so Mercury and its icon appear in
 * NeoForge's in-game Mods screen (works on both FML 4.x / 1.21.1 and FML 11.x / 26.x).
 *
 * Uses IDiscoveryPipeline.addPath(...) rather than JarContents so there is zero
 * dependency on FML-version-specific jarhandling packages.
 */
public final class MercuryNeoForgeLocator implements IModFileCandidateLocator {
    private static final String EMBEDDED_MOD_JAR = "META-INF/mercury-neoforge-mod.jar";

    @Override
    public void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline) {
        try {
            Path staged = stageMetadataJar();
            if (staged != null) {
                pipeline.addPath(
                    staged,
                    ModFileDiscoveryAttributes.DEFAULT.withLocator(this),
                    IncompatibleFileReporting.IGNORE
                );
            }
        } catch (Throwable t) {
            MercuryBootstrap.warn("Failed to register NeoForge modlist metadata: " + t.getMessage());
        }
    }

    @Override
    public String toString() {
        return "mercury";
    }

    private static Path stageMetadataJar() throws IOException {
        ClassLoader cl = MercuryNeoForgeLocator.class.getClassLoader();
        try (InputStream in = cl != null
            ? cl.getResourceAsStream(EMBEDDED_MOD_JAR)
            : ClassLoader.getSystemResourceAsStream(EMBEDDED_MOD_JAR)) {
            if (in == null) {
                return null;
            }
            Path metaDir = resolveMetaDir();
            Files.createDirectories(metaDir);

            Package pkg = MercuryNeoForgeLocator.class.getPackage();
            String rawVersion = pkg != null ? pkg.getImplementationVersion() : null;
            String safeVersion = (rawVersion != null && !rawVersion.isEmpty())
                ? rawVersion.replaceAll("[^A-Za-z0-9._+-]", "_")
                : "dev";

            Path target = metaDir.resolve("mercury-mod-" + safeVersion + ".jar");
            Path tmp = metaDir.resolve("mercury-mod-" + safeVersion + "." + ProcessHandle.current().pid() + ".tmp");
            try {
                Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
                try {
                    Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException atomicUnsupported) {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(tmp);
            }
            return target;
        }
    }

    private static Path resolveMetaDir() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String home = System.getProperty("user.home", "");
        if (os.contains("mac") && !home.isEmpty()) {
            return Path.of(home, "Library", "Caches", "Mercury", "meta");
        }
        return Path.of(System.getProperty("java.io.tmpdir", "."), "mercury-meta");
    }
}
