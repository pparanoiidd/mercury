package dev.mercury.forge;

import dev.mercury.MercuryBootstrap;
import net.minecraftforge.fml.loading.moddiscovery.AbstractJarFileModLocator;

import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Forge IModLocator hook (1.18.2 through 1.20.1).
 *
 * - On Forge 1.18.2 / 1.19.2 (before fmlearlydisplay existed), initArguments runs well
 *   before Minecraft initializes LWJGL/OpenGL, enabling WineMetalGL cleanly.
 * - On Forge 1.20.1 (47.4.12+), {@link MercuryForgeEarlyWindow} already initializes
 *   Mercury before Forge opens its early splash window, making initArguments a no-op.
 * - On Forge 1.20.1 (< 47.4.12) with earlyWindowControl=true, Forge has already loaded
 *   Apple OpenGL, so this logs a clear warning instead of a misleading success message.
 * - scanCandidates exposes Mercury's embedded Forge sub-JAR so Mercury (with its icon
 *   and Iris/Oculus mixin) appears in Forge's in-game Mods screen.
 */
public final class MercuryForgeLocator extends AbstractJarFileModLocator {
    private static final String EMBEDDED_MOD_JAR = "META-INF/mercury-forge-mod.jar";

    @Override
    public String name() {
        return "mercury";
    }

    @Override
    public Stream<Path> scanCandidates() {
        if (!MercuryBootstrap.isSupportedPlatform() || !MercuryBootstrap.hasWindowingBackend()) {
            return Stream.empty();
        }
        try {
            Path staged = MercuryBootstrap.stageEmbeddedModJar(EMBEDDED_MOD_JAR, "mercury-forge-mod");
            if (staged != null) {
                return Stream.of(staged);
            }
        } catch (Throwable t) {
            MercuryBootstrap.warn("Failed to register Forge mod metadata: " + t);
        }
        return Stream.empty();
    }

    @Override
    public void initArguments(Map<String, ?> arguments) {
        if (MercuryBootstrap.isInitialized()
            || !MercuryBootstrap.isSupportedHost()
            || !MercuryBootstrap.hasWindowingBackend()) {
            return;
        }
        if (isEarlyWindowEnabled()) {
            MercuryBootstrap.warn(
                "Forge's early window already initialized Apple OpenGL before Mercury could load. " +
                "Update Forge to 47.4.12+ (or set earlyWindowControl = false in config/fml.toml) to enable Mercury."
            );
            return;
        }
        MercuryBootstrap.initialize("Forge", Path.of(".mercury-cache"));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static boolean isEarlyWindowEnabled() {
        Class<?> fmlConfig = MercuryBootstrap.findClass("net.minecraftforge.fml.loading.FMLConfig");
        Class<?> configValue = MercuryBootstrap.findClass("net.minecraftforge.fml.loading.FMLConfig$ConfigValue");
        if (fmlConfig == null || configValue == null || !configValue.isEnum()) {
            return false;
        }
        try {
            Object earlyWindowKey = Enum.valueOf((Class<? extends Enum>) configValue, "EARLY_WINDOW_CONTROL");
            Object result = fmlConfig.getMethod("getBoolConfigValue", configValue).invoke(null, earlyWindowKey);
            return Boolean.TRUE.equals(result);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
