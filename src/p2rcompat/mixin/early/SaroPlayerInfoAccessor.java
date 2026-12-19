package p2rcompat.mixin.early;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.network.NetworkPlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** AbstractClientPlayer.getPlayerInfo(), for the Saro's Skin Changer fix. */
@Mixin(value = AbstractClientPlayer.class, remap = false)
public interface SaroPlayerInfoAccessor {
    @Invoker("getPlayerInfo")
    NetworkPlayerInfo p2rcompat$playerInfo();
}
