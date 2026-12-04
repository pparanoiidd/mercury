package net.neoforged.neoforgespi.locating;

import java.nio.file.Path;
import java.util.Optional;

public interface IDiscoveryPipeline {
    Optional<?> addPath(Path path, ModFileDiscoveryAttributes attributes, IncompatibleFileReporting reporting);
}
