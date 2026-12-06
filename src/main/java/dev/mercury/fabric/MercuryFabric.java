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
        FabricLoader loader = FabricLoader.getInstance();
        String mcVersion = loader.getModContainer("minecraft")
            .map(mc -> mc.getMetadata().getVersion().getFriendlyString())
            .orElse(null);
        MercuryBootstrap.initialize(
            "Fabric",
            loader.getGameDir().resolve(".mercury-cache"),
            loader.getGameDir(),
            loader.getLaunchArguments(true),
            mcVersion
        );
    }
}
