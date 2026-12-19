package p2rcompat.mixin.early;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * FermiumASM makes F3+C crash the game at once, and C is the zoom key, so a stray F3 during zoom ended the session.
 * Its check reads F3 and then C; C now reads as released there, which turns the combination off.
 */
@Mixin(value = Minecraft.class, priority = 2000, remap = false)
public abstract class DebugCrashKeyMixin {
    @Dynamic("Merged from FermiumASM's crash report mixin")
    @Redirect(method = "/checkForF3C/", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Keyboard;isKeyDown(I)Z", ordinal = 1), require = 0)
    private boolean p2rcompat$ignoreC(int key) {
        return false;
    }
}
