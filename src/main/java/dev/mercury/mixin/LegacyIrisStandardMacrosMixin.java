package dev.mercury.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Same as {@link IrisStandardMacrosMixin} for legacy Iris/Oculus (&lt; 1.7) package layout.
 */
@Mixin(targets = "net.coderbot.iris.gl.shader.StandardMacros", remap = false)
public abstract class LegacyIrisStandardMacrosMixin {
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
