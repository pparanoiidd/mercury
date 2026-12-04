package net.neoforged.neoforgespi.locating;

import net.neoforged.neoforgespi.ILaunchContext;

public interface IModFileCandidateLocator {
    void findCandidates(ILaunchContext context, IDiscoveryPipeline pipeline);
}
