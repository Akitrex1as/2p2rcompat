package p2rcompat.blackstone;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Client: the slab items use Future-MC's item models (the blocks use resources/assets/2p2rcompat/blockstates). */
public final class BlackstoneModels {
    @SubscribeEvent
    public void models(ModelRegistryEvent event) {
        if (!Blackstone.active()) return;
        for (int i = 0; i < Blackstone.SLABS.length; i++) {
            if (Blackstone.SLAB_ITEMS[i] == null) continue;
            ModelLoader.setCustomModelResourceLocation(Blackstone.SLAB_ITEMS[i], 0,
                    new ModelResourceLocation(Blackstone.SLABS[i][1], "inventory"));
        }
    }
}
