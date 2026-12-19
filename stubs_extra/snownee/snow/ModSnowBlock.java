package snownee.snow;

public class ModSnowBlock extends net.minecraft.block.BlockSnow {
    public static net.minecraft.block.properties.PropertyBool TILE;
    public static boolean canContainState(net.minecraft.block.state.IBlockState a0) { return false; }
    public static boolean placeLayersOn(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, int a2, boolean a3, boolean a4, int a5) { return false; }
}
