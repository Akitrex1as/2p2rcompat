package p2rcompat.mixin.early;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// A fast minecart runs over mobs and players on its way, harder the faster it goes.
@Mixin(targets = "net.minecraft.entity.item.EntityMinecart", remap = false)
public abstract class MinecartHitMixin {

    @Unique
    private boolean p2rcompat$fast;

    // Living entities are solid for a cart, so running into one would zero its motion: a fast cart goes through and throws them aside
    @Inject(method = "getCollisionBox", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$passThroughLiving(Entity other, CallbackInfoReturnable<AxisAlignedBB> cir) {
        if (p2rcompat$fast && other instanceof EntityLivingBase) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void p2rcompat$hitOnTheWay(CallbackInfo ci) {
        Entity cart = (Entity) (Object) this;
        if (cart.world.isRemote) {
            return;
        }
        // The real distance of the last tick: high speed rails move the cart again on top of its motion
        double dx = cart.posX - cart.prevPosX;
        double dy = cart.posY - cart.prevPosY;
        double dz = cart.posZ - cart.prevPosZ;
        double speed = Math.sqrt(dx * dx + dz * dz);
        p2rcompat$fast = speed >= 0.3;
        // Slower than 0.3 blocks per tick stays vanilla; a step over 8 blocks was a teleport rail, high speed rails stop near 5
        if (!p2rcompat$fast || speed > 8) {
            return;
        }
        // At 5 blocks per tick the cart jumps over a mob, so the whole way it travelled counts
        AxisAlignedBB box = cart.getEntityBoundingBox();
        AxisAlignedBB way = new AxisAlignedBB(
                Math.min(box.minX, box.minX - dx), Math.min(box.minY, box.minY - dy), Math.min(box.minZ, box.minZ - dz),
                Math.max(box.maxX, box.maxX - dx), Math.max(box.maxY, box.maxY - dy), Math.max(box.maxZ, box.maxZ - dz))
                .grow(0.2, 0, 0.2);
        double headingX = dx / speed;
        double headingZ = dz / speed;
        double lengthSq = speed * speed;
        EntityPlayer driver = null;
        for (Entity passenger : cart.getPassengers()) {
            if (passenger instanceof EntityPlayer) {
                driver = (EntityPlayer) passenger;
                break;
            }
        }
        // 0.4 blocks per tick, the top of a powered rail: 1 heart. 1: 4 hearts. 2: 11 hearts.
        float damage = (float) (8 * speed * Math.sqrt(speed));
        for (EntityLivingBase target : cart.world.getEntitiesWithinAABB(EntityLivingBase.class, way)) {
            if (target.isRiding()) {
                continue;
            }
            // Closest point of the way, so a wide box on a diagonal does not reach past the rails
            double toX = target.posX - cart.prevPosX;
            double toZ = target.posZ - cart.prevPosZ;
            double along = Math.max(0, Math.min(1, (toX * dx + toZ * dz) / lengthSq));
            double offX = toX - dx * along;
            double offZ = toZ - dz * along;
            double reach = 0.69 + target.width / 2;
            if (offX * offX + offZ * offZ > reach * reach) {
                continue;
            }
            // An empty cart would seat the mob instead of hitting it
            ((EntityRideCooldownAccessor) (Object) target).p2rcompat$setRideCooldown(10);
            // A player driver gets the kill on mobs, but must not need PvP to be enabled to hit another player
            Entity attacker = driver != null && !(target instanceof EntityPlayer) ? driver : cart;
            // Friends on shared rails can be knocked about, but a stray cart must not kill them outright: 4 hearts at most
            float hit = target instanceof EntityPlayer ? Math.min(damage, 8.0F) : damage;
            if (target.attackEntityFrom(new EntityDamageSource("p2rcompat_minecart", attacker), hit)) {
                double force = Math.min(speed, 2);
                double side = headingX * offZ - headingZ * offX >= 0 ? 0.3 : -0.3;
                target.addVelocity(headingX * force * 0.5 - headingZ * side, 0.25 + force * 0.15, headingZ * force * 0.5 + headingX * side);
                target.velocityChanged = true;
                cart.motionX *= 0.95;
                cart.motionZ *= 0.95;
            }
        }
    }
}
