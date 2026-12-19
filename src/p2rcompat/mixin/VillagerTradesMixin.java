package p2rcompat.mixin;

import jeresources.entry.VillagerEntry;
import micdoodle8.mods.galacticraft.core.entities.EntityAlienVillager;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import p2rcompat.AlienTrades;

// JER hands out villager levels counted from 1 but keeps the trades in a list counted from 0,
// so each row showed the next level's trades and the top level threw IndexOutOfBoundsException in JEI.
@Mixin(targets = "jeresources.jei.villager.VillagerWrapper", remap = false)
public abstract class VillagerTradesMixin {

    @Shadow
    @Final
    private VillagerEntry entry;

    @ModifyVariable(method = "getTrades", at = @At("HEAD"), argsOnly = true)
    private int p2rcompat$levelToIndex(int level) {
        return level - 1;
    }

    @ModifyArg(method = "drawInfo", index = 5, at = @At(value = "INVOKE",
            target = "Ljeresources/util/RenderHelper;renderEntity(IIFFFLnet/minecraft/entity/EntityLivingBase;)V"))
    private EntityLivingBase p2rcompat$drawAlien(EntityLivingBase villager) {
        return AlienTrades.NAME.equals(entry.getName()) ? new EntityAlienVillager(villager.field_70170_p) : villager;
    }
}
