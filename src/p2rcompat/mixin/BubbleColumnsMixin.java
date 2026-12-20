package p2rcompat.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Bubble Columns Backport looks every tick at the block each arrow and thrown item is in. For one at the edge of the loaded
 * world that loaded a chunk, the chunk's entities joined the list being walked through, and the server crashed with a
 * ConcurrentModificationException. It now gets a list of its own, without projectiles in chunks that are not loaded.
 */
@Mixin(targets = "com.xFra.WaterMechanics.RegistryHandler", remap = false)
public abstract class BubbleColumnsMixin {

    // opcode 180: GETFIELD
    @Redirect(method = "onWorldTick", at = @At(value = "FIELD", opcode = 180,
            target = "Lnet/minecraft/world/World;loadedEntityList:Ljava/util/List;"))
    private static List<Entity> p2rcompat$projectiles(World world) {
        List<Entity> all = world.loadedEntityList;
        List<Entity> found = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            Entity entity = all.get(i);
            if ((entity instanceof EntityThrowable || entity instanceof EntityArrow)
                    && world.isBlockLoaded(new BlockPos(entity))) {
                found.add(entity);
            }
        }
        return found;
    }
}
