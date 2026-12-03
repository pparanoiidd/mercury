package net.minecraftforge.fml.loading;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

public interface ImmediateWindowProvider {
    String name();

    Runnable initialize(String[] arguments);

    void updateFramebufferSize(IntConsumer width, IntConsumer height);

    long setupMinecraftWindow(
        IntSupplier width,
        IntSupplier height,
        Supplier<String> title,
        LongSupplier monitor
    );

    boolean positionWindow(
        Optional<Object> monitor,
        IntConsumer widthSetter,
        IntConsumer widthGetter,
        IntConsumer heightSetter,
        IntConsumer heightGetter
    );

    <T> Supplier<T> loadingOverlay(
        Supplier<?> mc,
        Supplier<?> ri,
        Consumer<Optional<Throwable>> ex,
        boolean fade
    );

    void updateModuleReads(ModuleLayer layer);

    void periodicTick();

    String getGLVersion();
}
