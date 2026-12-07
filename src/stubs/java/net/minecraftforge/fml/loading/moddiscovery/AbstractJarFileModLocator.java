package net.minecraftforge.fml.loading.moddiscovery;

import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.forgespi.locating.IModLocator;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Compile-only stub for Forge's AbstractJarFileModLocator (1.18.2 through 1.20.1).
 *
 * Inheriting from this class lets Forge's own implementation handle the scanMods()
 * return-type difference between 1.18.2 (List&lt;IModFile&gt;) and 1.19+ (List&lt;ModFileOrException&gt;).
 */
public abstract class AbstractJarFileModLocator implements IModLocator {
    @Override
    @SuppressWarnings("rawtypes")
    public List scanMods() {
        return List.of();
    }

    @Override
    public void scanFile(IModFile modFile, Consumer<Path> pathConsumer) {
    }

    @Override
    public boolean isValid(IModFile modFile) {
        return false;
    }

    public abstract Stream<Path> scanCandidates();
}
