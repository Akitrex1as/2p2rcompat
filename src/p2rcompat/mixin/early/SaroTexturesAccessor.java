package p2rcompat.mixin.early;

import java.util.Map;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** NetworkPlayerInfo.playerTextures and playerTexturesLoaded, for the Saro's Skin Changer fix. */
@Mixin(value = NetworkPlayerInfo.class, remap = false)
public interface SaroTexturesAccessor {
    @Accessor("playerTextures")
    Map<MinecraftProfileTexture.Type, ResourceLocation> p2rcompat$textures();

    @Accessor("playerTexturesLoaded")
    void p2rcompat$setTexturesLoaded(boolean loaded);
}
