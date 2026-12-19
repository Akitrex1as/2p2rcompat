package p2rcompat.mixin;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.missile.Missiles;

/**
 * The rocket assembler uses up one of everything in its matrix per rocket, the key included. The missile schematic
 * stays: it is put back into the key slot (matrix 10, the tile's slot 17) after each assembly.
 */
@Mixin(targets = {"galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityRocketAssembler"}, remap = false)
public abstract class RocketAssemblerKeyMixin {
    @Unique private static final int P2R_KEY_SLOT = 17;
    @Unique private ItemStack p2rcompat$key = ItemStack.field_190927_a;

    @Inject(method = {"compressIntoSlot"}, at = {@At("HEAD")})
    private void p2rcompat$rememberKey(int slot, CallbackInfo ci) {
        ItemStack key = ((IInventory) this).func_70301_a(P2R_KEY_SLOT);
        p2rcompat$key = !key.func_190926_b() && key.func_77973_b() == Missiles.schematic ? key.func_77946_l() : ItemStack.field_190927_a;
    }

    @Inject(method = {"compressIntoSlot"}, at = {@At("TAIL")})
    private void p2rcompat$keepKey(int slot, CallbackInfo ci) {
        IInventory inv = (IInventory) this;
        if (!p2rcompat$key.func_190926_b() && inv.func_70301_a(P2R_KEY_SLOT).func_190926_b()) {
            p2rcompat$key.func_190920_e(1);
            inv.func_70299_a(P2R_KEY_SLOT, p2rcompat$key);
        }
        p2rcompat$key = ItemStack.field_190927_a;
    }
}
