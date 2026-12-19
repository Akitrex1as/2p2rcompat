package p2rcompat.mixin;

import asmodeuscore.api.network.IMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   targets = {"asmodeuscore.core.network.packet.AsmodeusPacketHandler"},
   remap = false
)
public abstract class AsmodeusPacketHandlerMixin {
   @Redirect(
      method = {"channelRead0(Lio/netty/channel/ChannelHandlerContext;Lasmodeuscore/api/network/IMessage;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lasmodeuscore/api/network/IMessage;handleClientSide(Lnet/minecraft/entity/player/EntityPlayer;)V"
      )}
   )
   private void p2rcompat$handleOnClientThread(IMessage var1, EntityPlayer var2) {
      Minecraft var3 = Minecraft.func_71410_x();
      if (var3.func_152345_ab()) {
         var1.handleClientSide(var2);
      } else {
         var3.func_152344_a(() -> var1.handleClientSide(var2));
      }
   }
}
