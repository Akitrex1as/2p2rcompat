package p2rcompat.mixin;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import thedarkcolour.futuremc.network.GameModeSwitchPacket;

/**
 * Future MC's F3+F4 game mode switcher changes the game mode straight from the network thread. The entity tracker
 * was then updated while the server thread used it (ConcurrentModificationException), which disconnected the player.
 * Run the handler on the server thread instead.
 */
@Mixin(targets = "thedarkcolour.futuremc.network.GameModeSwitchPacket$Handler", remap = false)
public abstract class FutureGameModeMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "onMessage", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$onServerThread(GameModeSwitchPacket message, MessageContext ctx, CallbackInfoReturnable<IMessage> cir) {
        EntityPlayerMP player = ctx.getServerHandler().player;
        MinecraftServer server = player.server;
        if (server == null || server.isCallingFromMinecraftThread()) {
            return;
        }
        IMessageHandler<GameModeSwitchPacket, IMessage> self = (IMessageHandler<GameModeSwitchPacket, IMessage>) (Object) this;
        server.addScheduledTask(() -> self.onMessage(message, ctx));
        cir.setReturnValue(null);
    }
}
