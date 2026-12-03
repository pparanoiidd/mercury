package dev.mercury.neoforge;

import dev.mercury.MercuryBootstrap;
import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;

import java.nio.file.Path;

/**
 * NeoForge GraphicsBootstrapper service (FML 4.x / MC 1.21.1+ and FML 11.x / MC 26.x+).
 * Invoked by ImmediateWindowHandler before NeoForge's early display or Minecraft loads LWJGL.
 */
public final class MercuryNeoForge implements GraphicsBootstrapper {
    @Override
    public String name() {
        return "mercury";
    }

    @Override
    public void bootstrap(String[] arguments) {
        MercuryBootstrap.initialize("NeoForge", Path.of(".mercury-cache"));
    }
}
