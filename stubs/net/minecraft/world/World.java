package net.minecraft.world;

public abstract class World implements net.minecraft.world.IBlockAccess {
    public java.util.List<net.minecraft.tileentity.TileEntity> loadedTileEntityList;
    public boolean isRemote;
    public java.util.List<net.minecraft.entity.Entity> loadedEntityList;
    public java.util.List<net.minecraft.entity.player.EntityPlayer> playerEntities;
    public net.minecraft.world.WorldProvider provider;
    public java.util.Random rand;
    public net.minecraft.util.math.RayTraceResult rayTraceBlocks(net.minecraft.util.math.Vec3d a0, net.minecraft.util.math.Vec3d a1, boolean a2, boolean a3, boolean a4) { return null; }
    public boolean isAirBlock(net.minecraft.util.math.BlockPos a0) { return false; }
    public net.minecraft.world.WorldType getWorldType() { return null; }
    public net.minecraft.tileentity.TileEntity getTileEntity(net.minecraft.util.math.BlockPos a0) { return null; }
    public int getCombinedLight(net.minecraft.util.math.BlockPos a0, int a1) { return 0; }
    public boolean isBlockPowered(net.minecraft.util.math.BlockPos a0) { return false; }
    public int getLightFor(net.minecraft.world.EnumSkyBlock a0, net.minecraft.util.math.BlockPos a1) { return 0; }
    public net.minecraft.util.math.BlockPos getHeight(net.minecraft.util.math.BlockPos a0) { return null; }
    public <T extends net.minecraft.entity.Entity> java.util.List<T> getEntitiesWithinAABB(java.lang.Class<? extends T> a0, net.minecraft.util.math.AxisAlignedBB a1, com.google.common.base.Predicate<? super T> a2) { return null; }
    public net.minecraft.world.DifficultyInstance getDifficultyForLocation(net.minecraft.util.math.BlockPos a0) { return null; }
    public boolean destroyBlock(net.minecraft.util.math.BlockPos a0, boolean a1) { return false; }
    public boolean setBlockState(net.minecraft.util.math.BlockPos a0, net.minecraft.block.state.IBlockState a1) { return false; }
    public boolean checkLight(net.minecraft.util.math.BlockPos a0) { return false; }
    public boolean isBlockLoaded(net.minecraft.util.math.BlockPos a0) { return false; }
    public boolean isBlockLoaded(net.minecraft.util.math.BlockPos a0, boolean a1) { return false; }
    public net.minecraft.util.math.BlockPos getTopSolidOrLiquidBlock(net.minecraft.util.math.BlockPos a0) { return null; }
    public boolean canSeeSky(net.minecraft.util.math.BlockPos a0) { return false; }
    public void notifyNeighborsOfStateChange(net.minecraft.util.math.BlockPos a0, net.minecraft.block.Block a1, boolean a2) { }
    public net.minecraft.world.storage.MapStorage getMapStorage() { return null; }
    public net.minecraft.util.math.BlockPos getSpawnPoint() { return null; }
    public boolean setBlockToAir(net.minecraft.util.math.BlockPos a0) { return false; }
    public void markBlockRangeForRenderUpdate(net.minecraft.util.math.BlockPos a0, net.minecraft.util.math.BlockPos a1) { }
    public net.minecraft.util.math.BlockPos getPrecipitationHeight(net.minecraft.util.math.BlockPos a0) { return null; }
    public net.minecraft.world.chunk.Chunk getChunk(net.minecraft.util.math.BlockPos a0) { return null; }
    public net.minecraft.world.biome.Biome getBiome(net.minecraft.util.math.BlockPos a0) { return null; }
    public net.minecraft.block.state.IBlockState getBlockState(net.minecraft.util.math.BlockPos a0) { return null; }
    public boolean setBlockState(net.minecraft.util.math.BlockPos a0, net.minecraft.block.state.IBlockState a1, int a2) { return false; }
    public void playSound(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.SoundEvent a2, net.minecraft.util.SoundCategory a3, float a4, float a5) { }
    public void playSound(double a0, double a1, double a2, net.minecraft.util.SoundEvent a3, net.minecraft.util.SoundCategory a4, float a5, float a6, boolean a7) { }
    public void playSound(net.minecraft.entity.player.EntityPlayer a0, double a1, double a2, double a3, net.minecraft.util.SoundEvent a4, net.minecraft.util.SoundCategory a5, float a6, float a7) { }
    public int getHeight(int a0, int a1) { return 0; }
    public void neighborChanged(net.minecraft.util.math.BlockPos a0, net.minecraft.block.Block a1, net.minecraft.util.math.BlockPos a2) { }
    public int getHeight() { return 0; }
    public float getThunderStrength(float a0) { return 0; }
    public float getCelestialAngle(float a0) { return 0; }
    public boolean spawnEntity(net.minecraft.entity.Entity a0) { return false; }
    public float getBlockDensity(net.minecraft.util.math.Vec3d a0, net.minecraft.util.math.AxisAlignedBB a1) { return 0; }
    public net.minecraft.world.storage.ISaveHandler getSaveHandler() { return null; }
    public net.minecraft.world.chunk.IChunkProvider getChunkProvider() { return null; }
    public float getRainStrength(float a0) { return 0; }
    public <T extends net.minecraft.entity.Entity> java.util.List<T> getEntitiesWithinAABB(java.lang.Class<? extends T> a0, net.minecraft.util.math.AxisAlignedBB a1) { return null; }
    public net.minecraft.world.Explosion newExplosion(net.minecraft.entity.Entity a0, double a1, double a2, double a3, float a4, boolean a5, boolean a6) { return null; }
    public boolean isRaining() { return false; }
    public net.minecraft.util.math.RayTraceResult rayTraceBlocks(net.minecraft.util.math.Vec3d a0, net.minecraft.util.math.Vec3d a1, boolean a2) { return null; }
    public long getSeed() { return 0; }
    public net.minecraft.world.chunk.Chunk getChunk(int a0, int a1) { return null; }
    public net.minecraft.entity.Entity getEntityByID(int a0) { return null; }
    public net.minecraft.server.MinecraftServer getMinecraftServer() { return null; }
    public long getTotalWorldTime() { return 0; }
}
