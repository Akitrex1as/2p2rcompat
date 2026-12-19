package p2rcompat.missile;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Client side of the missiles: their look (MissileLook), item model, the schematic's tint, the station's tab. */
final class MissileClient {

    /** The schematic is Galacticraft's cargo-rocket schematic, tinted red. */
    static final int SCHEMATIC_TINT = 0xE06050;
    static final ModelResourceLocation ITEM = new ModelResourceLocation("2p2rcompat:missile", "inventory");

    private MissileClient() {
    }

    static void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityMissile.class, new IRenderFactory<EntityMissile>() {
            @Override
            public net.minecraft.client.renderer.entity.Render<? super EntityMissile> createRenderFor(
                    net.minecraft.client.renderer.entity.RenderManager manager) {
                return new MissileRender(manager);
            }
        });
        MinecraftForge.EVENT_BUS.register(new MissileClient.Models());
        MinecraftForge.EVENT_BUS.register(new StationTab());
    }

    public static final class Models {
        @SubscribeEvent
        public void models(ModelRegistryEvent event) {
            for (int i = 0; i < MissileItem.TIERS; i++) ModelLoader.setCustomModelResourceLocation(Missiles.missile, i, ITEM);
            Missiles.missile.setTileEntityItemStackRenderer(new MissileItemModel.Renderer());
            ModelLoader.setCustomModelResourceLocation(Missiles.schematic, 0,
                    new ModelResourceLocation("2p2rcompat:schematic_missile", "inventory"));
        }

        /** After Galacticraft has put its cargo rocket item model in place: ours wraps it. */
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void bake(ModelBakeEvent event) {
            MissileLook.reset();
            IBakedModel cargo = event.getModelRegistry().getObject(MissileLook.CARGO);
            if (cargo != null) event.getModelRegistry().putObject(ITEM, new MissileItemModel(cargo));
        }

        @SubscribeEvent
        public void colors(ColorHandlerEvent.Item event) {
            event.getItemColors().registerItemColorHandler(new net.minecraft.client.renderer.color.IItemColor() {
                @Override
                public int colorMultiplier(net.minecraft.item.ItemStack stack, int layer) {
                    return layer == 0 ? SCHEMATIC_TINT : -1;
                }
            }, Missiles.schematic);
        }
    }
}
