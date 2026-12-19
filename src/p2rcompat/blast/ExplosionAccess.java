package p2rcompat.blast;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** What ExplosionMixin exposes of an Explosion to the blast code. */
public interface ExplosionAccess {
    World p2rcompat$world();

    Entity p2rcompat$exploder();

    double p2rcompat$x();

    double p2rcompat$y();

    double p2rcompat$z();

    float p2rcompat$size();

    boolean p2rcompat$causesFire();

    boolean p2rcompat$damagesTerrain();

    List<BlockPos> p2rcompat$blocks();

    /** Entities a large blast hits later, as its wave reaches them (null: hit at once, as vanilla does). */
    List<Entity> p2rcompat$deferredEntities();

    void p2rcompat$setDeferredEntities(List<Entity> list);
}
