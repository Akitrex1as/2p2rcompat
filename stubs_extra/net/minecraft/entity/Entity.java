package net.minecraft.entity;

public abstract class Entity implements net.minecraft.command.ICommandSender {
    public boolean field_70128_L;
    public boolean field_70122_E;
    public boolean field_70123_F;
    public boolean field_70124_G;
    public float field_70143_R;
    public float field_70177_z;
    public float field_70125_A;
    public boolean func_70090_H() { return false; }
    public boolean func_180799_ab() { return false; }
    public net.minecraft.server.MinecraftServer func_184102_h() { return null; }
    public float field_70130_N;
    public float field_70131_O;
    public double field_70159_w;
    public double field_70161_v;
    public double field_70163_u;
    public double field_70165_t;
    public double field_70166_s;
    public double field_70167_r;
    public double field_70169_q;
    public net.minecraft.world.World field_70170_p;
    public double field_70179_y;
    public net.minecraft.util.math.AxisAlignedBB func_174813_aQ() { return null; }
    public java.util.List<net.minecraft.entity.Entity> func_184188_bt() { return null; }
    public net.minecraft.nbt.NBTTagCompound func_189511_e(net.minecraft.nbt.NBTTagCompound a0) { return null; }
    public void func_70020_e(net.minecraft.nbt.NBTTagCompound a0) { }
    public boolean func_70093_af() { return false; }
    public void func_70107_b(double a0, double a1, double a2) { }
    public <T> T getCapability(net.minecraftforge.common.capabilities.Capability<T> a0, net.minecraft.util.EnumFacing a1) { return null; }
    public float func_70047_e() { return 0; }
    public double field_70181_x;
    public boolean field_70133_I;
    public double func_70011_f(double a0, double a1, double a2) { return 0; }
    public boolean func_180427_aV() { return false; }
    public boolean func_70097_a(net.minecraft.util.DamageSource a0, float a1) { return false; }
    public float func_180428_a(net.minecraft.world.Explosion a0, net.minecraft.world.World a1, net.minecraft.util.math.BlockPos a2, net.minecraft.block.state.IBlockState a3) { return 0; }
    public boolean func_174816_a(net.minecraft.world.Explosion a0, net.minecraft.world.World a1, net.minecraft.util.math.BlockPos a2, net.minecraft.block.state.IBlockState a3, float a4) { return false; }
    public double field_70142_S;
    public double field_70137_T;
    public double field_70136_U;
    public double func_70092_e(double a0, double a1, double a2) { return 0; }
    public int field_70173_aa;
    public void func_145747_a(net.minecraft.util.text.ITextComponent a0) { }
    public int func_145782_y() { return 0; }
    public double func_174831_c(net.minecraft.util.math.BlockPos a0) { return 0; }
    public java.lang.String func_70005_c_() { return null; }
    public void func_70106_y() { }
    public float field_70127_C;
    public net.minecraft.network.datasync.EntityDataManager field_70180_af;
    public void func_70088_a() { }
    public java.util.UUID func_110124_au() { return null; }
    public net.minecraft.nbt.NBTTagCompound getEntityData() { return null; }
}
