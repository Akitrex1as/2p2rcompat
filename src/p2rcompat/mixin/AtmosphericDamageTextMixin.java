package p2rcompat.mixin;

import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Spacesuit Required hardcodes its two warnings. The server sends a key so each player reads their own language.
@Mixin(targets = "net.xofol.spacesuitrequired.AtmosphericDamage", remap = false)
public abstract class AtmosphericDamageTextMixin {

    // A sealed room or an oxygen bubble counts as safe. The mod only acts every 60 ticks, so the check runs as rarely.
    @Inject(method = "onPlayerTick", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$safeInBreathableAir(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (event.player.field_70173_aa % 60 == 0 && OxygenUtil.isAABBInBreathableAirBlock(event.player)) {
            ci.cancel();
        }
    }

    @Redirect(method = "onPlayerTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;func_145747_a(Lnet/minecraft/util/text/ITextComponent;)V"))
    private void p2rcompat$translateWarning(EntityPlayer player, ITextComponent message) {
        String key = message.func_150260_c().contains("too high") ? "p2rcompat.atmosphere.high_pressure" : "p2rcompat.atmosphere.vacuum";
        player.func_145747_a(new TextComponentTranslation(key));
    }
}
