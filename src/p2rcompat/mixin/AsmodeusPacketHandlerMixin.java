package p2rcompat.mixin;

import asmodeuscore.api.network.IMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * AsmodeusCore handles client packets right on the network thread, and ACPacketSimple opens the planet map from there.
 * The client thread then drew a screen that was still being set up and crashed: a null Minecraft, or a list changing
 * under its iterator. The packets are now handled on the client thread.
 */
@Mixin(targets = "asmodeuscore.core.network.packet.AsmodeusPacketHandler", remap = false)
public abstract class AsmodeusPacketHandlerMixin {

    @Redirect(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lasmodeuscore/api/network/IMessage;)V",
            at = @At(value = "INVOKE",
                    target = "Lasmodeuscore/api/network/IMessage;handleClientSide(Lnet/minecraft/entity/player/EntityPlayer;)V"))
    private void p2rcompat$handleOnClientThread(IMessage message, EntityPlayer player) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isCallingFromMinecraftThread()) {
            message.handleClientSide(player);
        } else {
            mc.addScheduledTask(() -> message.handleClientSide(player));
        }
    }
}
