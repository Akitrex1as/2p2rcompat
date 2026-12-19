package p2rcompat;

import com.sarocesch.sarosskinchanger.network.NetworkHandler;
import com.sarocesch.sarosskinchanger.network.SkinSyncPacket;
import com.sarocesch.sarosskinchanger.util.SkinManager;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.ServerTickEvent;

public final class SaroSkinSync {
   private SaroSkinSync() {
   }

   public static void init(boolean var0) {
      if (Loader.isModLoaded("sarosskinchanger")) {
         MinecraftForge.EVENT_BUS.register(var0 ? new SaroSkinSync.Client() : new SaroSkinSync.Server());
      }
   }

   public static final class Client {
      private Map<UUID, String> pending;
      private boolean failed;
      private int tick;

      @SubscribeEvent
      public void onTick(ClientTickEvent var1) {
         if (var1.phase == Phase.END && !this.failed && ++this.tick % 10 == 0) {
            try {
               if (this.pending == null) {
                  Field var2 = SkinManager.class.getDeclaredField("pendingSkins");
                  var2.setAccessible(true);
                  this.pending = (Map<UUID, String>)var2.get(null);
               }

               if (!this.pending.isEmpty()) {
                  SkinManager.playerSkins.putAll(this.pending);
                  this.pending.clear();
               }
            } catch (Exception var3) {
               this.failed = true;
               System.out.println("[2P2Rcompat] Saro pending skins unavailable: " + var3);
            }
         }
      }
   }

   public static final class Server {
      private static final int DELAY = 40;
      private final Map<UUID, Integer> due = new HashMap<>();
      private int tick;

      @SubscribeEvent
      public void onLogin(PlayerLoggedInEvent var1) {
         this.due.put(var1.player.func_110124_au(), this.tick + DELAY);
      }

      @SubscribeEvent
      public void onTick(ServerTickEvent var1) {
         if (var1.phase == Phase.END) {
            this.tick++;
            if (!this.due.isEmpty()) {
               MinecraftServer var2 = FMLCommonHandler.instance().getMinecraftServerInstance();
               if (var2 != null) {
                  ArrayList<EntityPlayerMP> var3 = new ArrayList<>(var2.func_184103_al().func_181057_v());
                  Iterator var4 = this.due.entrySet().iterator();

                  while (var4.hasNext()) {
                     Entry var5 = (Entry)var4.next();
                     if ((Integer)var5.getValue() <= this.tick) {
                        var4.remove();
                        EntityPlayerMP var6 = null;

                        for (EntityPlayerMP var8 : var3) {
                           if (((UUID)var5.getKey()).equals(var8.func_110124_au())) {
                              var6 = var8;
                           }
                        }

                        if (var6 != null) {
                           SkinSyncPacket var11 = packet(var6);

                           for (EntityPlayerMP var9 : var3) {
                              if (var11 != null) {
                                 NetworkHandler.INSTANCE.sendTo(var11, var9);
                              }

                              if (var9 != var6) {
                                 SkinSyncPacket var10 = packet(var9);
                                 if (var10 != null) {
                                    NetworkHandler.INSTANCE.sendTo(var10, var6);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      private static SkinSyncPacket packet(EntityPlayerMP var0) {
         try {
            String var1 = SkinManager.getPlayerSkin(var0);
            if (var1 == null) {
               return null;
            } else {
               File var2 = SkinManager.getSkinFile(var1);
               return var2 != null && var2.isFile() ? new SkinSyncPacket(var0.func_110124_au(), var1, true, Files.readAllBytes(var2.toPath())) : null;
            }
         } catch (Exception var3) {
            System.out.println("[2P2Rcompat] Could not send the skin of " + var0.func_70005_c_() + ": " + var3);
            return null;
         }
      }
   }
}
