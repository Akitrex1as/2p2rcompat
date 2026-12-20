package p2rcompat.shader;

import com.demonica.celeritas.terrain.ShaderBlockContexts;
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

    /** Apart, so that the game without Demonica never looks for its classes. */
    private static final class Demonica {

        static boolean inUse() {
            return IrisApi.getInstance().isShaderPackInUse();
        }

        static BlockRenderLayer movedTo(Block block) {
            return ShaderBlockContexts.layerOverride(block);
        }
    }
}
