package p2rcompat.torch;

import dev.lambdaurora.lambdynlights.api.item.ItemLightSource;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSources;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Galacticraft swaps any held torch in a vacuum to unlit_torch_lit, whose block has light level 14.
 * Celeritas Dynamic Lights reads its JSON files before mod items exist, so a JSON entry for this item
 * is silently dropped. Registering through its API after item registration works instead.
 */
public final class TorchLight {
    private static final ResourceLocation TORCH = new ResourceLocation("galacticraftcore:unlit_torch_lit");

    private TorchLight() {
    }

    public static void disableHeldLight() {
        if (!ForgeRegistries.ITEMS.containsKey(TORCH)) {
            System.out.println("[2P2Rcompat] Item not found: " + TORCH);
            return;
        }
        ItemLightSources.registerItemLightSource(new ItemLightSource.StaticItemLightSource(
                new ResourceLocation("2p2rcompat:unlit_torch_lit"), ForgeRegistries.ITEMS.getValue(TORCH), 0));
        // The static map only becomes active on load(); func_71410_x = getMinecraft, func_110442_L = getResourceManager
        ItemLightSources.load(Minecraft.func_71410_x().func_110442_L());
        System.out.println("[2P2Rcompat] Held light disabled for " + TORCH);
    }
}
