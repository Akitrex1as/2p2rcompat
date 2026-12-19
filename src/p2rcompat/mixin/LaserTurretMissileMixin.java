package p2rcompat.mixin;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.missile.Defence;
import p2rcompat.missile.Turrets;

/**
 * Galacticraft's laser turret shoots down combat missiles before anything else; which ones and when is Turrets' call.
 * Charge, power, the shot and its beam stay the turret's own.
 */
@Mixin(targets = "micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret", remap = false)
public abstract class LaserTurretMissileMixin {

    @Shadow private UUID ownerUUID;
    @Shadow public int targettedEntity;
    @Shadow public boolean active;

    private TileEntity self() {
        return (TileEntity) (Object) this;
    }

    private boolean aimsAtMissile() {
        World world = self().func_145831_w();
        return world != null && targettedEntity != -1 && Turrets.isMissile(world.func_73045_a(targettedEntity));
    }

    /**
     * Galacticraft picks a target once a second, and a missile falls up to 100 blocks meanwhile: here the turret looks
     * every tick, so it fires as soon as a missile comes below its ceiling. While one is still above, it drops any
     * other target, keeping its charge for the missile.
     */
    @Inject(method = "func_73660_a", at = @At("HEAD"))
    private void p2rcompat$watch(CallbackInfo ci) {
        World world = self().func_145831_w();
        if (world == null || world.field_72995_K) return;
        Defence.noteTicking(world, self().func_174877_v(), Defence.TURRET);
        if (aimsAtMissile()) return;
        Entity missile = Turrets.target(self(), ownerUUID);
        if (missile != null) {
            active = true;
            targettedEntity = missile.func_145782_y();
        } else if (targettedEntity != -1 && Turrets.waiting(self(), ownerUUID)) {
            active = false;
            targettedEntity = -1;
        }
    }

    /** Galacticraft's own once-a-second choice: a missile first, and nothing else while one is on its way. */
    @Inject(method = "updateTarget", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$missiles(CallbackInfoReturnable<Entity> cir) {
        Entity missile = Turrets.target(self(), ownerUUID);
        if (missile != null) cir.setReturnValue(missile);
        else if (Turrets.waiting(self(), ownerUUID)) cir.setReturnValue(null);
    }

    /** The shot: its sound plays right after the turret has hit its target. */
    @Inject(method = "func_73660_a", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/World;func_184133_a(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/SoundEvent;Lnet/minecraft/util/SoundCategory;FF)V"))
    private void p2rcompat$shot(CallbackInfo ci) {
        Turrets.shot(self(), targettedEntity);
    }

    /** Its aim reaches players this far (Galacticraft: 25 blocks), so the beam at a missile high up is seen. */
    @Inject(method = "getPacketRange", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$range(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(160.0);
    }

    /** While it aims at a missile, the turret is drawn even off screen: its beam goes up out of view. */
    @Inject(method = "getRenderBoundingBox", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$box(CallbackInfoReturnable<AxisAlignedBB> cir) {
        if (aimsAtMissile()) cir.setReturnValue(TileEntity.INFINITE_EXTENT_AABB);
    }
}
