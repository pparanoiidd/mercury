package net.minecraftforge.forgespi.locating;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Compile-only stub for Forge's IModLocator (1.18.2 through 1.20.1).
 *
 * In Forge 1.18.2 (forgespi 4.x), scanMods() returns List<IModFile>; in Forge 1.19+
 * (forgespi 6.x/7.x), IModLocator extends IModProvider and scanMods() returns
 * List<ModFileOrException>. Because Java erases both return types to raw List and
 * all other method descriptors match identically, one implementation works across all.
 */
public interface IModLocator {
    String name();

    @SuppressWarnings("rawtypes")
    List scanMods();

    void scanFile(IModFile modFile, Consumer<Path> pathConsumer);

    void initArguments(Map<String, ?> arguments);

    boolean isValid(IModFile modFile);
}
