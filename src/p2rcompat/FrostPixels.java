package p2rcompat;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.orecruncher.dsurround.client.weather.frost.FrostFace;
import org.orecruncher.dsurround.client.weather.frost.FrostFaces;
import org.orecruncher.dsurround.client.weather.frost.IFrostWorld;
import org.orecruncher.lib.io.Streams;

/**
 * Dynamic Surroundings' frost on windows, made to fit the pack (user request, 2026-12-07; DSFrost*Mixin).
 * <ul>
 * <li>DS draws the frost from a smooth texture of 128 texels a block. Its shader is replaced with one drawing it in
 * pixels of 1/16 block (assets/2p2rcompat/shaders/frost.frag), and each window's offset into the texture is moved onto
 * that grid, so the frost's pixels sit on the glass's pixels;</li>
 * <li>a window frosts only on a side facing open air. Snow lying in front of it is not air, so the lowest panes of a
 * snowy house stayed clear: snow lower than a block counts as open;</li>
 * <li>a pane under Snow Real Magic's snow is a snow block holding the pane, so DS did not see a window there.</li>
 * </ul>
 */
public final class FrostPixels {

    private static final String SHADER = "/assets/2p2rcompat/shaders/frost.frag";
    /** Pixels across DS' frost texture: 4 blocks of 16. */
    private static final float CELLS = 64.0F;

    private FrostPixels() {
    }

    /** The shader source DS asks for: ours for the frost's fragment shader. */
    public static String source(ResourceLocation res) throws Exception {
        if ("dsurround".equals(res.func_110624_b()) && "shaders/frost.frag".equals(res.func_110623_a())) {
            try (InputStream in = FrostPixels.class.getResourceAsStream(SHADER)) {
                if (in != null) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    for (int n; (n = in.read(buf)) > 0; ) {
                        out.write(buf, 0, n);
                    }
                    return new String(out.toByteArray(), StandardCharsets.UTF_8);
                }
            }
        }
        return Streams.readResourceAsString(res);
    }

    /** A window's offset into the frost texture, on the pixel grid. */
    public static float snapOffset(float offset) {
        return (float) Math.floor(offset * CELLS) / CELLS;
    }

    /** Snow in front of a window that DS took for a solid block. */
    public static boolean open(IFrostWorld world, BlockPos pos) {
        IBlockAccess blocks = world.blocks();
        IBlockState state = blocks.func_180495_p(pos);
        if (!(state.func_177230_c() instanceof BlockSnow)) {
            return false;
        }
        if (SnowSteps.holds(state)) {
            IBlockState inside = SnowSteps.contained(blocks, pos);
            if (inside == null) {
                return false;
            }
            AxisAlignedBB box = inside.func_185890_d(blocks, pos);
            return box == null || box.field_72337_e - box.field_72338_b < 1.0E-4;
        }
        return state.func_177227_a().contains(BlockSnow.field_176315_a) && state.func_177229_b(BlockSnow.field_176315_a) < 8;
    }

    /** DS's window check, and SRM's snow holding something (the pane is looked at in faces). */
    public static boolean frosts(IFrostWorld world, IBlockState state) {
        return world.frosts(state) || SnowSteps.holds(state);
    }

    /** The frost faces of a block; for SRM's snow, of the window it holds. */
    public static void faces(IFrostWorld world, BlockPos pos, IBlockState state, Consumer<FrostFace> out) {
        if (SnowSteps.holds(state) && !world.frosts(state)) {
            IBlockState inside = SnowSteps.contained(world.blocks(), pos);
            if (inside == null || !world.frosts(inside)) {
                return;
            }
            state = inside;
        }
        FrostFaces.facesOf(world, pos, state, out);
    }
}
