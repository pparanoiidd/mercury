package dev.mercury.neoforge;

import dev.mercury.MercuryBootstrap;
import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFileCandidateLocator;
import net.neoforged.neoforgespi.locating.IncompatibleFileReporting;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;

import java.nio.file.Path;

/**
 * Registers Mercury's embedded sub-JAR so Mercury (with its icon and Iris mixin)
 * appears in NeoForge's in-game Mods screen (FML 4.x / 1.21.1 and FML 11.x+ / 26.x+).
 *
 * Uses IDiscoveryPipeline.addPath(...) rather than JarContents so there is zero
 * dependency on FML-version-specific jarhandling packages.
 */
public final class MercuryNeoForgeLocator implements IModFileCandidateLocator {
    private static final String EMBEDDED_MOD_JAR = "META-INF/mercury-neoforge-mod.jar";

    @Override
    public void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline) {
        if (!MercuryBootstrap.isSupportedPlatform() || !MercuryBootstrap.hasWindowingBackend()) {
            return;
        }
        try {
            Path staged = MercuryBootstrap.stageEmbeddedModJar(EMBEDDED_MOD_JAR, "mercury-neoforge-mod");
            if (staged != null) {
                pipeline.addPath(
                    staged,
                    ModFileDiscoveryAttributes.DEFAULT.withLocator(this),
                    IncompatibleFileReporting.IGNORE
                );
            }
        } catch (Throwable t) {
            MercuryBootstrap.warn("Failed to register NeoForge mod metadata: " + t);
        }
    }

    @Override
    public String toString() {
        return "mercury";
    }
}
