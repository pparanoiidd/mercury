package net.minecraftforge.forgespi.locating;

import java.util.List;

public interface IDependencyLocator extends IModProvider {
    List<IModFile> scanMods(Iterable<IModFile> loadedMods);
}
