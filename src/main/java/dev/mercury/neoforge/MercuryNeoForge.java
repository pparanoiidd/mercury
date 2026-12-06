package dev.mercury.neoforge;

import dev.mercury.MercuryBootstrap;
import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;

import java.nio.file.Path;

/**
 * NeoForge GraphicsBootstrapper service (FML 4.x / MC 1.21.1+ and FML 11.x+ / MC 26.x+).
 * Invoked by ImmediateWindowHandler before NeoForge's early display or Minecraft loads LWJGL.
 */
public final class MercuryNeoForge implements GraphicsBootstrapper {
    @Override
    public String name() {
        return "mercury";
    }

    @Override
    public void bootstrap(String[] arguments) {
        Path gameDir = null;
        String mcVersion = null;
        try {
            ClassLoader cl = GraphicsBootstrapper.class.getClassLoader();
            Class<?> fml = Class.forName("net.neoforged.fml.loading.FMLLoader", false,
                cl != null ? cl : ClassLoader.getSystemClassLoader());
            Object loader = fml.getMethod("getCurrentOrNull").invoke(null);
            if (loader != null) {
                gameDir = (Path) fml.getMethod("getGameDir").invoke(loader);
                Object info = fml.getMethod("getVersionInfo").invoke(loader);
                if (info != null) {
                    mcVersion = (String) info.getClass().getMethod("mcVersion").invoke(info);
                }
            }
        } catch (Throwable ignored) {
            // FML 4.x (MC 1.21.x): getCurrentOrNull() does not exist; mcVersion stays null (< 26.2).
        }
        Path fallbackCache = (gameDir != null ? gameDir : Path.of(".")).resolve(".mercury-cache");
        MercuryBootstrap.initialize("NeoForge", fallbackCache, gameDir, arguments, mcVersion);
    }
}
