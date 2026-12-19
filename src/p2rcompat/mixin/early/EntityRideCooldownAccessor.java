package p2rcompat.mixin.early;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Sets Entity.rideCooldown, the ticks an entity cannot get into a boat or cart. Used by MinecartHitMixin. */
@Mixin(targets = "net.minecraft.entity.Entity", remap = false)
public interface EntityRideCooldownAccessor {

    @Accessor(value = "field_184245_j", remap = false)
    void p2rcompat$setRideCooldown(int ticks);
}
