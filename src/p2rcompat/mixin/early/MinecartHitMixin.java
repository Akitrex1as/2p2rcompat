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
    @Inject(method = "func_70114_g", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$passThroughLiving(Entity other, CallbackInfoReturnable<AxisAlignedBB> cir) {
        if (p2rcompat$fast && other instanceof EntityLivingBase) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "func_70071_h_", at = @At("HEAD"))
    private void p2rcompat$hitOnTheWay(CallbackInfo ci) {
        Entity cart = (Entity) (Object) this;
        if (cart.field_70170_p.field_72995_K) {
            return;
        }
        // The real distance of the last tick: high speed rails move the cart again on top of its motion
        double dx = cart.field_70165_t - cart.field_70169_q;
        double dy = cart.field_70163_u - cart.field_70167_r;
        double dz = cart.field_70161_v - cart.field_70166_s;
        double speed = Math.sqrt(dx * dx + dz * dz);
        p2rcompat$fast = speed >= 0.3;
        // Slower than 0.3 blocks per tick stays vanilla; a step over 8 blocks was a teleport rail, high speed rails stop near 5
        if (!p2rcompat$fast || speed > 8) {
            return;
        }
        // At 5 blocks per tick the cart jumps over a mob, so the whole way it travelled counts
        AxisAlignedBB box = cart.func_174813_aQ();
        AxisAlignedBB way = new AxisAlignedBB(
                Math.min(box.field_72340_a, box.field_72340_a - dx), Math.min(box.field_72338_b, box.field_72338_b - dy), Math.min(box.field_72339_c, box.field_72339_c - dz),
                Math.max(box.field_72336_d, box.field_72336_d - dx), Math.max(box.field_72337_e, box.field_72337_e - dy), Math.max(box.field_72334_f, box.field_72334_f - dz))
                .func_72314_b(0.2, 0, 0.2);
        double headingX = dx / speed;
        double headingZ = dz / speed;
        double lengthSq = speed * speed;
        EntityPlayer driver = null;
        for (Entity passenger : cart.func_184188_bt()) {
            if (passenger instanceof EntityPlayer) {
                driver = (EntityPlayer) passenger;
                break;
            }
        }
        // 0.4 blocks per tick, the top of a powered rail: 1 heart. 1: 4 hearts. 2: 11 hearts.
        float damage = (float) (8 * speed * Math.sqrt(speed));
        for (EntityLivingBase target : cart.field_70170_p.func_72872_a(EntityLivingBase.class, way)) {
            if (target.func_184218_aH()) {
                continue;
            }
            // Closest point of the way, so a wide box on a diagonal does not reach past the rails
            double toX = target.field_70165_t - cart.field_70169_q;
            double toZ = target.field_70161_v - cart.field_70166_s;
            double along = Math.max(0, Math.min(1, (toX * dx + toZ * dz) / lengthSq));
            double offX = toX - dx * along;
            double offZ = toZ - dz * along;
            double reach = 0.69 + target.field_70130_N / 2;
            if (offX * offX + offZ * offZ > reach * reach) {
                continue;
            }
            // An empty cart would seat the mob instead of hitting it
            ((EntityRideCooldownAccessor) (Object) target).p2rcompat$setRideCooldown(10);
            // A player driver gets the kill on mobs, but must not need PvP to be enabled to hit another player
            Entity attacker = driver != null && !(target instanceof EntityPlayer) ? driver : cart;
            // Friends on shared rails can be knocked about, but a stray cart must not kill them outright: 4 hearts at most
            float hit = target instanceof EntityPlayer ? Math.min(damage, 8.0F) : damage;
            if (target.func_70097_a(new EntityDamageSource("p2rcompat_minecart", attacker), hit)) {
                double force = Math.min(speed, 2);
                double side = headingX * offZ - headingZ * offX >= 0 ? 0.3 : -0.3;
                target.func_70024_g(headingX * force * 0.5 - headingZ * side, 0.25 + force * 0.15, headingZ * force * 0.5 + headingX * side);
                target.field_70133_I = true;
                cart.field_70159_w *= 0.95;
                cart.field_70179_y *= 0.95;
            }
        }
    }
}
