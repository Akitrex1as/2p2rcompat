package p2rcompat.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/**
 * Tau Ceti f corals dropped nothing (their drop item is null) and cannot be silk-touched, so the only living thing of
 * that world could not be taken home. They now drop themselves.
 */
@Mixin(targets = "galaxyspace.systems.TauCetiSystem.planets.tauceti_f.blocks.TauCeti_F_Corals", remap = false)
public abstract class TauCetiCoralMixin {

    /** getItemDropped */
    @Inject(method = "getItemDropped", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$dropSelf(IBlockState state, Random random, int fortune, CallbackInfoReturnable<Item> cir) {
        cir.setReturnValue(Item.getItemFromBlock((Block) (Object) this));
    }

    /** damageDropped: the drop keeps the coral's type (the block returned 0, brain coral, for every type). */
    @Inject(method = "damageDropped", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$keepType(IBlockState state, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(((Block) (Object) this).getMetaFromState(state));
    }
}
