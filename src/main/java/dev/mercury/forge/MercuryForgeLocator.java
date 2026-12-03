package dev.mercury.forge;

import dev.mercury.MercuryBootstrap;
import net.minecraftforge.forgespi.locating.IDependencyLocator;
import net.minecraftforge.forgespi.locating.IModFile;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Fallback Forge 1.20.1 hook for instances where earlyWindowControl=false in fml.toml.
 * No-op when {@link MercuryForgeEarlyWindow} has already initialized Mercury.
 */
public final class MercuryForgeLocator implements IDependencyLocator {
    @Override
    public String name() {
        return "mercury";
    }

    @Override
    public List<IModFile> scanMods(Iterable<IModFile> loadedMods) {
        return Collections.emptyList();
    }

    @Override
    public void scanFile(IModFile modFile, Consumer<Path> pathConsumer) {
    }

    @Override
    public void initArguments(Map<String, ?> arguments) {
        MercuryBootstrap.initialize("Forge", Path.of(".mercury-cache"));
    }

    @Override
    public boolean isValid(IModFile modFile) {
        return false;
    }
}
