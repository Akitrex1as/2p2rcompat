package p2rcompat.shader;

import com.demonica.celeritas.terrain.ShaderBlockContexts;
import net.coderbot.iris.Iris;
import net.coderbot.iris.pipeline.DeferredWorldRenderingPipeline;
import net.coderbot.iris.pipeline.WorldRenderingPhase;
import net.coderbot.iris.pipeline.WorldRenderingPipeline;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.block.Block;
import net.minecraft.util.BlockRenderLayer;

/** Asks Demonica, which is optional, whether shaders are on. */
public final class Shaders {

    private static final boolean INSTALLED =
            Shaders.class.getClassLoader().getResource("net/irisshaders/iris/api/v0/IrisApi.class") != null;

    private Shaders() {
    }

    public static boolean inUse() {
        return INSTALLED && Demonica.inUse();
    }

    /** The layer the shader pack draws this block in instead of its own, or null. */
    public static BlockRenderLayer movedTo(Block block) {
        return INSTALLED ? Demonica.movedTo(block) : null;
    }

    /** Whether a held or dropped item or one in a frame is being drawn in the world, by the programs {@link PackEdits} changed for it. */
    public static boolean drawsItems() {
        return INSTALLED && Demonica.drawsItems();
    }

    /** Apart, so that the game without Demonica never looks for its classes. */
    private static final class Demonica {

        static boolean inUse() {
            return IrisApi.getInstance().isShaderPackInUse();
        }

        static boolean drawsItems() {
            WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();
            // not in menus, where an item is drawn without the shader pack
            if (!(pipeline instanceof DeferredWorldRenderingPipeline)
                    || !((DeferredWorldRenderingPipeline) pipeline).shouldOverrideShaders()) {
                return false;
            }
            WorldRenderingPhase phase = pipeline.getPhase();
            return phase == WorldRenderingPhase.HAND_SOLID || phase == WorldRenderingPhase.HAND_TRANSLUCENT
                    || phase == WorldRenderingPhase.ENTITIES;
        }

        static BlockRenderLayer movedTo(Block block) {
            return ShaderBlockContexts.layerOverride(block);
        }
    }
}
