package p2rcompat;

import micdoodle8.mods.galacticraft.core.entities.EntityAlienVillager;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.village.MerchantRecipeList;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The trades of Galacticraft's alien villager for JEI: Just Enough Resources only reads Forge's villager professions, and
 * the alien keeps its trades in a private field of its own. VillagersHelperMixin adds them to JER.
 */
public final class AlienTrades {

    /** JER shows this page's title as the translation of entity.Villager.<NAME>. */
    public static final String NAME = "p2rcompat_alien";

    private AlienTrades() {
    }

    /** The alien has no levels: it offers all its trades at once, so they share one row. */
    public static List<List<EntityVillager.ITradeList>> levels() {
        List<EntityVillager.ITradeList> trades = new ArrayList<>();
        try {
            Field field = EntityAlienVillager.class.getDeclaredField("DEFAULT_TRADE_LIST_MAP");
            field.setAccessible(true);
            for (EntityAlienVillager.ITradeList trade : (EntityAlienVillager.ITradeList[]) field.get(null)) {
                trades.add(new EntityVillager.ITradeList() {
                    @Override
                    public void addMerchantRecipe(IMerchant merchant, MerchantRecipeList recipes, Random random) {
                        trade.modifyMerchantRecipeList(recipes, random);
                    }
                });
            }
        } catch (ReflectiveOperationException e) {
            System.out.println("[2P2Rcompat] Alien villager trades are not available in JEI: " + e);
        }
        return Collections.singletonList(trades);
    }
}
