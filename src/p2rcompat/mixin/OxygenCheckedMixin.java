package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.OxygenChecked;

import java.util.HashSet;

/**
 * Galacticraft's breathable-air search keeps the blocks it has visited in one static HashSet. The search itself is
 * synchronized, but every caller replaces that set outside the lock, so the client and server threads of a single
 * player world raced on it; one thread could see the other's half-built set and crash with "this.map is null"
 * (seen while Tau Ceti f generated, where every placed block asks for breathable air). Each thread now has its own set.
 */
@Mixin(targets = "micdoodle8.mods.galacticraft.core.util.OxygenUtil", remap = false)
public abstract class OxygenCheckedMixin {

    private static final String CHECKED = "Lmicdoodle8/mods/galacticraft/core/util/OxygenUtil;checked:Ljava/util/HashSet;";
    // bytecode instructions that read and write a static field
    private static final int GETSTATIC = 178;
    private static final int PUTSTATIC = 179;

    @Redirect(method = {"isInOxygenBlock", "isInOxygenAndThermalBlock", "checkTorchHasOxygen", "testContactWithBreathableAir"},
            at = @At(value = "FIELD", target = CHECKED, opcode = GETSTATIC), require = 1, allow = 64)
    private static HashSet<?> p2rcompat$get() {
        return OxygenChecked.get();
    }

    @Redirect(method = {"isInOxygenBlock", "isInOxygenAndThermalBlock", "checkTorchHasOxygen"},
            at = @At(value = "FIELD", target = CHECKED, opcode = PUTSTATIC), require = 1, allow = 64)
    private static void p2rcompat$set(HashSet<?> set) {
        OxygenChecked.set(set);
    }
}
