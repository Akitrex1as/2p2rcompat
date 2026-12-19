package p2rcompat.mixin;

import net.minecraft.block.Block;
import p2rcompat.HighSpeedRail;
import net.minecraft.client.renderer.block.statemap.IStateMapper;
import net.minecraftforge.client.model.ModelLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The mod maps only the four flat states to models; let the high-speed rail use its full blockstate file instead. */
@Mixin(targets = "info.u_team.useful_railroads.block.BlockCustomRailPowered", remap = false)
public abstract class HighSpeedRailModelMixin {
    @Redirect(method = "registerModel", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/client/model/ModelLoader;setCustomStateMapper(Lnet/minecraft/block/Block;Lnet/minecraft/client/renderer/block/statemap/IStateMapper;)V"))
    private void p2rcompat$defaultMapper(Block block, IStateMapper mapper) {
        if (!HighSpeedRail.is(block)) {
            ModelLoader.setCustomStateMapper(block, mapper);
        }
    }
}
