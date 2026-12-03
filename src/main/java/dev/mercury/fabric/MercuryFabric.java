package dev.mercury.fabric;

import dev.mercury.MercuryBootstrap;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/**
 * Fabric PreLaunch entrypoint that delegates to {@link MercuryBootstrap}.
 */
public final class MercuryFabric implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        MercuryBootstrap.initialize(
            "Fabric",
            FabricLoader.getInstance().getGameDir().resolve(".mercury-cache")
        );
    }
}
