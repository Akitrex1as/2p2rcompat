package p2rcompat.mixin.early;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** EntityPlayer.speedInAir: how hard the movement keys push a player who is in the air (vanilla 0.02). */
@Mixin(targets = "net.minecraft.entity.player.EntityPlayer", remap = false)
public interface PlayerAirSpeedAccessor {

    @Accessor(value = "field_71102_ce", remap = false)
    float p2rcompat$getAirSpeed();

    @Accessor(value = "field_71102_ce", remap = false)
    void p2rcompat$setAirSpeed(float speed);
}
