package p2rcompat;

import java.util.HashMap;
import java.util.Map;
import net.darkhax.gamestages.GameStageHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

/**
 * After the first flight (landing on the Moon, game stage p2r_moon) the Antique Atlas of that player becomes the
 * «Планшет-карта»: a terse name, flat biome colours on a dark screen in a dark bezel. Client side only: the stage is
 * the client copy GameStages keeps in sync, the textures are swapped where Antique Atlas binds them
 * (AtlasRenderHelper), the name where the item builds it. Textures: tools/atlas_tablet.py.
 */
public final class AtlasTablet {
    public static final String STAGE = "p2r_moon";
    private static final Map<ResourceLocation, ResourceLocation> SWAPS = new HashMap<>();

    private AtlasTablet() {}

    public static boolean active() {
        EntityPlayerSP player = Minecraft.func_71410_x().field_71439_g;
        return player != null && GameStageHelper.hasStage(player, STAGE);
    }

    /** antiqueatlas:textures/<path> -> p2rcompat:textures/atlas_tablet/<path> when that file exists, else unchanged */
    public static ResourceLocation swap(ResourceLocation loc) {
        if (loc == null || !"antiqueatlas".equals(loc.func_110624_b()) || !active()) return loc;
        ResourceLocation to = SWAPS.get(loc);
        if (to == null) {
            String path = loc.func_110623_a();
            to = loc;
            if (path.startsWith("textures/")) {
                ResourceLocation cand = new ResourceLocation("p2rcompat", "textures/atlas_tablet/" + path.substring("textures/".length()));
                try {
                    if (Minecraft.func_71410_x().func_110442_L().func_110536_a(cand) != null) to = cand;
                } catch (Exception missing) {
                    // no tablet version of this texture: keep the original
                }
            }
            SWAPS.put(loc, to);
        }
        return to;
    }

    /** name of a filled atlas: «Планшет-карта #3» */
    public static String name(int id) {
        return I18n.func_135052_a("item.p2rcompat.tablet_map.name") + " #" + id;
    }

    public static String emptyName() {
        return I18n.func_135052_a("item.p2rcompat.tablet_map_empty.name");
    }
}
