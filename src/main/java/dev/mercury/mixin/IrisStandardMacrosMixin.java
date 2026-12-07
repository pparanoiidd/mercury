package dev.mercury.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reports MC_OS_WINDOWS to Iris/Oculus shader packs while WineMetalGL provides OpenGL 4.6,
 * so packs do not disable features gated on Apple's OpenGL 4.1 (e.g. Complementary Colored Lighting).
 */
@Mixin(targets = "net.irisshaders.iris.gl.shader.StandardMacros", remap = false)
public abstract class IrisStandardMacrosMixin {
    @Inject(method = "getOsString", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void mercury$reportWindowsOs(CallbackInfoReturnable<String> cir) {
        String glLib = System.getProperty("org.lwjgl.opengl.libname");
        if (glLib != null && glLib.endsWith("libwmglhost.dylib")) {
            String keepMac = System.getenv("MERCURY_KEEP_MAC_OS");
            if (!"1".equals(keepMac) && !"true".equalsIgnoreCase(keepMac)) {
                cir.setReturnValue("MC_OS_WINDOWS");
            }
        }
    }
}
