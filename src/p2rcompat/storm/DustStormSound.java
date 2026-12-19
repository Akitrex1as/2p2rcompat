package p2rcompat.storm;

import asmodeuscore.core.astronomy.dimension.world.data.DustStormSaveData;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import org.orecruncher.dsurround.client.sound.Sounds;

public class DustStormSound {
   private static final String MARS = "mars";
   private static final String MARS_DIMENSION = "planet.mars";
   private static final int RADIUS = 10;
   private static final float STORM_VOLUME = 0.625F;
   private static final int GEAR_NOT_PRESENT = -1;
   private static final double SOUND_BOX = 0.0015;
   private final Random random = new Random();
   private int soundCounter;

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (var1.phase == Phase.END) {
         Minecraft var2 = Minecraft.func_71410_x();
         WorldClient var3 = var2.field_71441_e;
         Entity var4 = var2.func_175606_aa();
         if (var3 != null && var4 != null && !var2.func_147113_T() && Sounds.DUST != null) {
            if (MARS_DIMENSION.equals(var3.field_73011_w.func_186058_p().func_186065_b())) {
               float var5 = Math.min(DustStormSaveData.get(var3, MARS).getStormStrength(1.0F), 1.0F);
               if (!(var5 <= 0.0F)) {
                  int var6 = (int)Math.floor(var4.field_70165_t);
                  int var7 = (int)Math.floor(var4.field_70163_u);
                  int var8 = (int)Math.floor(var4.field_70161_v);
                  int var9 = (int)(100.0F * var5 * var5);
                  BlockPos var10 = null;

                  for (int var11 = 0; var11 < var9; var11++) {
                     int var12 = var6 + this.random.nextInt(RADIUS) - this.random.nextInt(RADIUS);
                     int var13 = var8 + this.random.nextInt(RADIUS) - this.random.nextInt(RADIUS);
                     BlockPos var14 = var3.func_175725_q(new BlockPos(var12, 0, var13));
                     if (var14.func_177956_o() <= var7 + RADIUS && var14.func_177956_o() >= var7 - RADIUS) {
                        var10 = var14;
                     }
                  }

                  if (var10 != null && this.random.nextInt(50) < this.soundCounter++) {
                     this.soundCounter = 0;
                     if (this.canHear(var2.field_71439_g, var3, var10)) {
                        this.playDust(var3, var4, var10, var5);
                     }
                  }
               }
            }
         }
      }
   }

   private boolean canHear(EntityPlayerSP var1, World var2, BlockPos var3) {
      if (var1 == null) {
         return false;
      } else {
         PlayerGearData var4 = (PlayerGearData)ClientProxyCore.playerItemData.get(PlayerUtil.getName(var1));
         if (var4 != null && var4.getFrequencyModule() != GEAR_NOT_PRESENT) {
            return true;
         } else {
            double var5 = (double)var3.func_177958_n() + 0.5;
            double var7 = (double)var3.func_177956_o() + 0.5;
            double var9 = (double)var3.func_177952_p() + 0.5;
            return OxygenUtil.isAABBInBreathableAirBlock(var1)
               && OxygenUtil.isAABBInBreathableAirBlock(
                  var2, new AxisAlignedBB(var5 - SOUND_BOX, var7 - SOUND_BOX, var9 - SOUND_BOX, var5 + SOUND_BOX, var7 + SOUND_BOX, var9 + SOUND_BOX)
               );
         }
      }
   }

   private void playDust(World var1, Entity var2, BlockPos var3, float var4) {
      boolean var5 = (double)var3.func_177956_o() > var2.field_70163_u + 1.0
         && var1.func_175725_q(new BlockPos((int)Math.floor(var2.field_70165_t), 0, (int)Math.floor(var2.field_70161_v))).func_177956_o()
            > (int)Math.floor(var2.field_70163_u);
      float var6 = (var5 ? 0.5F : 1.0F) - (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
      var1.func_184134_a(
         (double)var3.func_177958_n() + 0.5,
         (double)var3.func_177956_o() + 0.5,
         (double)var3.func_177952_p() + 0.5,
         Sounds.DUST,
         SoundCategory.WEATHER,
         var4 * STORM_VOLUME,
         var6,
         false
      );
   }
}
