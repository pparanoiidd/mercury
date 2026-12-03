package dev.mercury.forge;

import dev.mercury.MercuryBootstrap;
import net.minecraftforge.fml.loading.ImmediateWindowProvider;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Forge 1.20.1 early-window hook.
 *
 * Loaded by ModDirTransformerDiscoverer into Layer.SERVICE, which ServiceLoader iterates
 * strictly before fmlearlydisplay (in Layer.BOOT). Returning "mercury" causes Forge's
 * ImmediateWindowHandler to keep searching and select "fmlearlywindow" — after Mercury
 * has already configured LWJGL to use WineMetalGL.
 */
public final class MercuryForgeEarlyWindow implements ImmediateWindowProvider {
    @Override
    public String name() {
        MercuryBootstrap.initialize("Forge", Path.of(".mercury-cache"));
        return "mercury";
    }

    @Override
    public Runnable initialize(String[] arguments) {
        return () -> {};
    }

    @Override
    public void updateFramebufferSize(IntConsumer width, IntConsumer height) {
    }

    @Override
    public long setupMinecraftWindow(
        IntSupplier width,
        IntSupplier height,
        Supplier<String> title,
        LongSupplier monitor
    ) {
        return 0L;
    }

    @Override
    public boolean positionWindow(
        Optional<Object> monitor,
        IntConsumer widthSetter,
        IntConsumer widthGetter,
        IntConsumer heightSetter,
        IntConsumer heightGetter
    ) {
        return false;
    }

    @Override
    public <T> Supplier<T> loadingOverlay(
        Supplier<?> mc,
        Supplier<?> ri,
        Consumer<Optional<Throwable>> ex,
        boolean fade
    ) {
        return () -> null;
    }

    @Override
    public void updateModuleReads(ModuleLayer layer) {
    }

    @Override
    public void periodicTick() {
    }

    @Override
    public String getGLVersion() {
        return "4.6";
    }
}
