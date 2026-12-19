package p2rcompat;

import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Registers the orientation module item (OrientationModule) and its NASA Workbench schematic (OrientationSchematic). */
public final class OrientationItems {

    @SubscribeEvent
    public void items(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(OrientationModule.createItem());
        event.getRegistry().register(OrientationSchematic.createItem());
    }

    /** Client: the item's model. */
    public static final class Models {
        @SubscribeEvent
        public void models(net.minecraftforge.client.event.ModelRegistryEvent event) {
            net.minecraftforge.client.model.ModelLoader.setCustomModelResourceLocation(OrientationModule.item, 0,
                    new net.minecraft.client.renderer.block.model.ModelResourceLocation(
                            "2p2rcompat:orientation_module", "inventory"));
            net.minecraftforge.client.model.ModelLoader.setCustomModelResourceLocation(OrientationSchematic.item, 0,
                    new net.minecraft.client.renderer.block.model.ModelResourceLocation(
                            "2p2rcompat:schematic_orientation", "inventory"));
        }
    }
}
