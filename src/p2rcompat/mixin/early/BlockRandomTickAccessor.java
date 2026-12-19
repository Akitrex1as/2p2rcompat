package p2rcompat.mixin.early;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Block.needsRandomTick: packed ice and some modded ices do not tick randomly, so they could never melt (IceMelt). */
@Mixin(targets = "net.minecraft.block.Block", remap = false)
public interface BlockRandomTickAccessor {

    @Accessor(value = "needsRandomTick", remap = false)
    void p2rcompat$setRandomTick(boolean tick);
}
