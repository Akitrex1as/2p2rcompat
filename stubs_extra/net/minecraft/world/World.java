package net.minecraft.world;

public abstract class World implements net.minecraft.world.IBlockAccess {
    public net.minecraft.world.chunk.Chunk func_175726_f(net.minecraft.util.math.BlockPos a0) { return null; }
    public boolean field_72995_K;
    public net.minecraft.world.WorldProvider field_73011_w;
    public java.util.Random field_73012_v;
    public net.minecraft.util.math.RayTraceResult func_147447_a(net.minecraft.util.math.Vec3d a0, net.minecraft.util.math.Vec3d a1, boolean a2, boolean a3, boolean a4) { return null; }
    public boolean func_175623_d(net.minecraft.util.math.BlockPos a0) { return false; }
    public net.minecraft.world.WorldType func_175624_G() { return null; }
    public net.minecraft.tileentity.TileEntity func_175625_s(net.minecraft.util.math.BlockPos a0) { return null; }
    public net.minecraft.world.DifficultyInstance func_175649_E(net.minecraft.util.math.BlockPos a0) { return null; }
    public boolean func_175655_b(net.minecraft.util.math.BlockPos a0, boolean a1) { return false; }
    public boolean func_175656_a(net.minecraft.util.math.BlockPos a0, net.minecraft.block.state.IBlockState a1) { return false; }
    public boolean func_175667_e(net.minecraft.util.math.BlockPos a0) { return false; }
    public net.minecraft.util.math.BlockPos func_175672_r(net.minecraft.util.math.BlockPos a0) { return null; }
    public boolean func_175698_g(net.minecraft.util.math.BlockPos a0) { return false; }
    public net.minecraft.util.math.BlockPos func_175725_q(net.minecraft.util.math.BlockPos a0) { return null; }
    public net.minecraft.block.state.IBlockState func_180495_p(net.minecraft.util.math.BlockPos a0) { return null; }
    public boolean func_180501_a(net.minecraft.util.math.BlockPos a0, net.minecraft.block.state.IBlockState a1, int a2) { return false; }
    public void func_184133_a(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.SoundEvent a2, net.minecraft.util.SoundCategory a3, float a4, float a5) { }
    public void func_184134_a(double a0, double a1, double a2, net.minecraft.util.SoundEvent a3, net.minecraft.util.SoundCategory a4, float a5, float a6, boolean a7) { }
    public void func_184148_a(net.minecraft.entity.player.EntityPlayer a0, double a1, double a2, double a3, net.minecraft.util.SoundEvent a4, net.minecraft.util.SoundCategory a5, float a6, float a7) { }
    public boolean func_72838_d(net.minecraft.entity.Entity a0) { return false; }
    public net.minecraft.world.storage.ISaveHandler func_72860_G() { return null; }
    public net.minecraft.world.chunk.IChunkProvider func_72863_F() { return null; }
    public <T extends net.minecraft.entity.Entity> java.util.List<T> func_72872_a(java.lang.Class<? extends T> a0, net.minecraft.util.math.AxisAlignedBB a1) { return null; }
    public net.minecraft.world.Explosion func_72885_a(net.minecraft.entity.Entity a0, double a1, double a2, double a3, float a4, boolean a5, boolean a6) { return null; }
    public net.minecraft.util.math.RayTraceResult func_72901_a(net.minecraft.util.math.Vec3d a0, net.minecraft.util.math.Vec3d a1, boolean a2) { return null; }
    public long func_72905_C() { return 0; }
    public net.minecraft.world.chunk.Chunk func_72964_e(int a0, int a1) { return null; }
    public java.util.List<net.minecraft.entity.player.EntityPlayer> field_73010_i;
    public boolean func_175678_i(net.minecraft.util.math.BlockPos a0) { return false; }
    public void func_175704_b(net.minecraft.util.math.BlockPos a0, net.minecraft.util.math.BlockPos a1) { }
    public int func_72800_K() { return 0; }
    public net.minecraft.world.biome.Biome func_180494_b(net.minecraft.util.math.BlockPos a0) { return null; }
    public void func_190524_a(net.minecraft.util.math.BlockPos a0, net.minecraft.block.Block a1, net.minecraft.util.math.BlockPos a2) { }
    public boolean func_175664_x(net.minecraft.util.math.BlockPos a0) { return false; }
    public int func_175642_b(net.minecraft.world.EnumSkyBlock a0, net.minecraft.util.math.BlockPos a1) { return 0; }
    public float func_72867_j(float a0) { return 0; }
    public float func_72819_i(float a0) { return 0; }
    public boolean func_72896_J() { return false; }
    public boolean func_175708_f(net.minecraft.util.math.BlockPos a0, boolean a1) { return false; }
    public float func_72842_a(net.minecraft.util.math.Vec3d a0, net.minecraft.util.math.AxisAlignedBB a1) { return 0; }
    public void func_175685_c(net.minecraft.util.math.BlockPos a0, net.minecraft.block.Block a1, boolean a2) {}
    public void func_175702_c(int a0) { }
    public float func_72971_b(float a0) { return 0; }
    public net.minecraft.util.math.BlockPos func_175645_m(net.minecraft.util.math.BlockPos a0) { return null; }
    public int func_175626_b(net.minecraft.util.math.BlockPos a0, int a1) { return 0; }
    public net.minecraft.world.storage.MapStorage func_175693_T() { return null; }
    public net.minecraft.server.MinecraftServer func_73046_m() { return null; }
    public long func_82737_E() { return 0; }
    public net.minecraft.util.math.BlockPos func_175694_M() { return null; }
    public boolean func_175640_z(net.minecraft.util.math.BlockPos a0) { return false; }
    public java.util.List<net.minecraft.tileentity.TileEntity> field_147482_g;
    public java.util.List<net.minecraft.entity.Entity> field_72996_f;
    public net.minecraft.entity.Entity func_73045_a(int a0) { return null; }
}
