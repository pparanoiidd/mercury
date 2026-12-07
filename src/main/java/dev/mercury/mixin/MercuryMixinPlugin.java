package dev.mercury.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Conditionally applies Mercury's Iris/Oculus StandardMacros mixin only on Apple Silicon Macs
 * when the target Iris/Oculus class is actually present on the classpath.
 */
public final class MercuryMixinPlugin implements IMixinConfigPlugin {
    private static final AtomicBoolean LOGGED = new AtomicBoolean(false);

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!isAppleSiliconMac() || isOptedOut()) {
            return false;
        }
        try {
            return MixinService.getService().getBytecodeProvider().getClassNode(targetClassName) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        String glLib = System.getProperty("org.lwjgl.opengl.libname");
        if (glLib != null && glLib.endsWith("libwmglhost.dylib") && !isOptedOut() && LOGGED.compareAndSet(false, true)) {
            log("[Mercury] Reporting MC_OS_WINDOWS to shader packs (OpenGL 4.6 over Metal).");
        }
    }

    private static boolean isAppleSiliconMac() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        return os.contains("mac") && ("aarch64".equals(arch) || "arm64".equals(arch));
    }

    private static boolean isOptedOut() {
        return isTruthyEnv("MERCURY_DISABLE")
            || isTruthyEnv("WINEMETALGL_DISABLE")
            || isTruthyEnv("MERCURY_KEEP_MAC_OS");
    }

    private static boolean isTruthyEnv(String name) {
        String value = System.getenv(name);
        return "1".equals(value) || "true".equalsIgnoreCase(value);
    }

    private static void log(String msg) {
        try {
            Class<?> factory = Class.forName("org.slf4j.LoggerFactory");
            Class<?> loggerClass = Class.forName("org.slf4j.Logger");
            Object logger = factory.getMethod("getLogger", String.class).invoke(null, "Mercury");
            loggerClass.getMethod("info", String.class).invoke(logger, msg);
            return;
        } catch (Throwable ignored) {
        }
        System.out.println(msg);
    }
}
