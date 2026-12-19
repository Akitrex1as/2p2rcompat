package net.minecraftforge.event.world;

public class ExplosionEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public static class Detonate extends net.minecraftforge.event.world.ExplosionEvent {
        public Detonate(net.minecraft.world.World a0, net.minecraft.world.Explosion a1, java.util.List a2) {}
        protected Detonate() {}
        public java.util.List<net.minecraft.util.math.BlockPos> getAffectedBlocks() { return null; }
        public net.minecraft.world.Explosion getExplosion() { return null; }
        public net.minecraft.world.World getWorld() { return null; }
    }
}
