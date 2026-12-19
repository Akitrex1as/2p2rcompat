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
        EntityPlayerMP player = ctx.getServerHandler().field_147369_b;
        MinecraftServer server = player.field_71133_b;
        if (server == null || server.func_152345_ab()) {
            return;
        }
        IMessageHandler<GameModeSwitchPacket, IMessage> self = (IMessageHandler<GameModeSwitchPacket, IMessage>) (Object) this;
        server.func_152344_a(() -> self.onMessage(message, ctx));
        cir.setReturnValue(null);
    }
}
