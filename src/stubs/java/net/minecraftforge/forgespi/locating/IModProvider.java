package net.minecraftforge.forgespi.locating;

import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;

public interface IModProvider {
    String name();

    void scanFile(IModFile modFile, Consumer<Path> pathConsumer);

    void initArguments(Map<String, ?> arguments);

    boolean isValid(IModFile modFile);
}
