package p2rcompat.mixin.early;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.blast.BlastPlanner;
import p2rcompat.blast.ExplosionAccess;

/**
 * The explosion side of BlastPlanner:
 *  - doExplosionA takes the list worked out while the fuse burned, if there is one, and then skips its own rays (the
 *    three 16-step ray loops run zero times);
 *  - its rays stop at chunks nobody has loaded instead of generating them;
 *  - a blast of size BlastPlanner.BIG and up keeps the entities it hits for the wave (Forge's detonate event still
 *    sees and filters them first);
 *  - doExplosionB, on the server, first drops air from the list and hands a large blast's blocks to a wave.
 */
@Mixin(targets = "net.minecraft.world.Explosion", remap = false)
public abstract class ExplosionMixin implements ExplosionAccess {

    @Shadow @Final private boolean field_77286_a;
    @Shadow @Final private boolean field_82755_b;
    @Shadow @Final private World field_77287_j;
    @Shadow @Final private double field_77284_b;
    @Shadow @Final private double field_77285_c;
    @Shadow @Final private double field_77282_d;
    @Shadow @Final private Entity field_77283_e;
    @Shadow @Final private float field_77280_f;
    @Shadow @Final private List<BlockPos> field_77281_g;

    @Unique private boolean p2rcompat$planned;
    @Unique private List<Entity> p2rcompat$later;
    @Unique private long p2rcompat$started;

    @Inject(method = "func_77278_a", at = @At("HEAD"))
    private void p2rcompat$takePlan(CallbackInfo ci) {
        p2rcompat$started = System.nanoTime();
        p2rcompat$planned = BlastPlanner.prefill(this);
    }

    @ModifyConstant(method = "func_77278_a", constant = @Constant(intValue = 16))
    private int p2rcompat$skipRays(int steps) {
        return p2rcompat$planned ? 0 : steps;
    }

    @Redirect(method = "func_77278_a", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;func_180495_p(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;"))
    private IBlockState p2rcompat$rayBlock(World world, BlockPos pos) {
        return BlastPlanner.rayBlock(world, pos);
    }

    @Redirect(method = "func_77278_a", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/event/ForgeEventFactory;onExplosionDetonate(Lnet/minecraft/world/World;Lnet/minecraft/world/Explosion;Ljava/util/List;D)V"))
    private void p2rcompat$keepForWave(World world, Explosion explosion, List<Entity> list, double radius) {
        // what ForgeEventFactory.onExplosionDetonate does
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.world.ExplosionEvent.Detonate(world, explosion, list));
        if (!world.field_72995_K && field_77280_f >= BlastPlanner.BIG) {
            p2rcompat$later = new ArrayList<>(list);
            list.clear();
        }
    }

    @Inject(method = "func_77279_a", at = @At("HEAD"))
    private void p2rcompat$beforeBreaking(boolean spawnParticles, CallbackInfo ci) {
        BlastPlanner.beforeBreaking(this);
    }

    @Inject(method = "func_77279_a", at = @At("RETURN"))
    private void p2rcompat$timed(boolean spawnParticles, CallbackInfo ci) {
        if (p2rcompat$started != 0L && !field_77287_j.field_72995_K) {
            BlastPlanner.blastTime(System.nanoTime() - p2rcompat$started, this);
            p2rcompat$started = 0L;
        }
    }

    public World p2rcompat$world() {
        return field_77287_j;
    }

    public Entity p2rcompat$exploder() {
        return field_77283_e;
    }

    public double p2rcompat$x() {
        return field_77284_b;
    }

    public double p2rcompat$y() {
        return field_77285_c;
    }

    public double p2rcompat$z() {
        return field_77282_d;
    }

    public float p2rcompat$size() {
        return field_77280_f;
    }

    public boolean p2rcompat$causesFire() {
        return field_77286_a;
    }

    public boolean p2rcompat$damagesTerrain() {
        return field_82755_b;
    }

    public List<BlockPos> p2rcompat$blocks() {
        return field_77281_g;
    }

    public List<Entity> p2rcompat$deferredEntities() {
        return p2rcompat$later;
    }

    public void p2rcompat$setDeferredEntities(List<Entity> list) {
        p2rcompat$later = list;
    }
}
