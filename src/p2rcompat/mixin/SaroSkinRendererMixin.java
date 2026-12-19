package p2rcompat.mixin;

import java.util.UUID;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import p2rcompat.mixin.early.SaroPlayerInfoAccessor;
import p2rcompat.mixin.early.SaroTexturesAccessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Saro's Skin Changer applied a custom skin by deleting the texture at the player's current skin location and loading
 * its own texture there. On an offline server every player without a Mojang skin shares one location (steve.png or
 * alex.png), so two players with custom skins kept deleting each other's GL texture every second: white skins and an
 * endless "nicht korrekt angewendet, lade neu" loop.
 *
 * Instead, give each player their own skin entry: the player's NetworkPlayerInfo texture map points at Saro's
 * per-player dynamic texture, and resetting just removes that entry so the default skin comes back. Nothing is deleted.
 */
@Mixin(targets = "com.sarocesch.sarosskinchanger.render.SkinRenderer", remap = false)
public abstract class SaroSkinRendererMixin {

    @Shadow
    public static void removeSkinTexture(UUID uuid) {
        throw new AssertionError();
    }

    @Inject(method = "replacePlayerSkin", at = @At("HEAD"), cancellable = true)
    private static void p2rcompat$ownSkinEntry(AbstractClientPlayer player, ResourceLocation skin, CallbackInfo ci) {
        NetworkPlayerInfo info = ((SaroPlayerInfoAccessor) player).p2rcompat$playerInfo();
        if (info != null && skin != null) {
            SaroTexturesAccessor textures = (SaroTexturesAccessor) info;
            textures.p2rcompat$setTexturesLoaded(true);
            textures.p2rcompat$textures().put(MinecraftProfileTexture.Type.SKIN, skin);
        }
        ci.cancel();
    }

    @Inject(method = "resetPlayerSkin", at = @At("HEAD"), cancellable = true)
    private static void p2rcompat$dropSkinEntry(AbstractClientPlayer player, CallbackInfo ci) {
        NetworkPlayerInfo info = ((SaroPlayerInfoAccessor) player).p2rcompat$playerInfo();
        if (info != null) {
            ((SaroTexturesAccessor) info).p2rcompat$textures().remove(MinecraftProfileTexture.Type.SKIN);
        }
        removeSkinTexture(player.func_110124_au());
        ci.cancel();
    }
}
