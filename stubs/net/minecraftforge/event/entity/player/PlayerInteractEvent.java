package net.minecraftforge.event.entity.player;

public class PlayerInteractEvent extends net.minecraftforge.event.entity.player.PlayerEvent {
    public net.minecraft.entity.player.EntityPlayer getEntityPlayer() { return null; }
    public net.minecraft.item.ItemStack getItemStack() { return null; }
    public net.minecraft.util.math.BlockPos getPos() { return null; }
    public net.minecraft.world.World getWorld() { return null; }
    public void setCanceled(boolean a0) { }
    public void setCancellationResult(net.minecraft.util.EnumActionResult a0) { }
    public static class RightClickBlock extends net.minecraftforge.event.entity.player.PlayerInteractEvent {
        public net.minecraft.util.math.BlockPos getPos() { return null; }
        public net.minecraft.world.World getWorld() { return null; }
    }
    public static class RightClickItem extends net.minecraftforge.event.entity.player.PlayerInteractEvent {
    }
}
