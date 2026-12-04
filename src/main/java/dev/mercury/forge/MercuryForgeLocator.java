package dev.mercury.forge;

import dev.mercury.MercuryBootstrap;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.forgespi.locating.IModLocator;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Forge IModLocator hook (1.18.2 through 1.20.1).
 *
 * - On Forge 1.18.2 / 1.19.2 (before fmlearlydisplay existed), this runs well before
 *   Minecraft initializes LWJGL/OpenGL, enabling WineMetalGL cleanly.
 * - On Forge 1.20.1 (47.4.12+), {@link MercuryForgeEarlyWindow} already initializes
 *   Mercury before Forge opens its early splash window, making this a no-op.
 * - On Forge 1.20.1 (< 47.4.12) with earlyWindowControl=true, Forge has already loaded
 *   Apple OpenGL, so this logs a clear warning instead of a misleading success message.
 */
public final class MercuryForgeLocator implements IModLocator {
    @Override
    public String name() {
        return "mercury";
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List scanMods() {
        return Collections.emptyList();
    }

    @Override
    public void scanFile(IModFile modFile, Consumer<Path> pathConsumer) {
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

    @Override
    public boolean isValid(IModFile modFile) {
        return false;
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
