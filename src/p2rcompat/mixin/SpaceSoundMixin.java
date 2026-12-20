package p2rcompat.mixin;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.registry.RegistryNamespaced;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * In space without a frequency module Galacticraft plays every sound again, much quieter. It looks the sound up in the
 * game's registry, but the sounds of Dynamic Surroundings (footsteps, for one) are not there, so they stayed at full volume
 * and each wrote "Sound event null!" to the log. A sound is found by its name alone, so a missing entry is made here.
 */
@Mixin(targets = "micdoodle8.mods.galacticraft.core.event.EventHandlerGC", remap = false)
public abstract class SpaceSoundMixin {

    @Redirect(method = "onSoundPlayed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/registry/RegistryNamespaced;func_82594_a(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object p2rcompat$unregisteredToo(RegistryNamespaced<ResourceLocation, SoundEvent> registry, Object name) {
        SoundEvent sound = registry.getObject((ResourceLocation) name);
        return sound != null ? sound : new SoundEvent((ResourceLocation) name);
    }
}
