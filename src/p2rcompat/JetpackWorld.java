package p2rcompat;

import java.lang.ref.WeakReference;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.TransformerHooks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.WorldProvider;

/** What the jetpack needs to know about the world it flies on: gravity, air, free fall. */
final class JetpackWorld {

    /** Vanilla's gravity (blocks/tick^2), which here stands for the real 9.81 m/s^2. */
    static final double VANILLA_G = 0.08;
    private static final double MAX_DENSITY = 100.0;

    /** The world last asked about (weakly, or a left world would stay in memory) and its air. */
    private static WeakReference<WorldProvider> densityProvider = new WeakReference<>(null);
    private static double density;

    private JetpackWorld() {
    }

    /** Gravity on the player in blocks/tick^2: Galacticraft's, its gravity armor included; vanilla's on other worlds. */
    static double gravity(EntityPlayer player) {
        return TransformerHooks.getGravityForEntity(player);
    }

    /** Space stations: Galacticraft runs its own free fall there, the jetpack does nothing. */
    static boolean zeroG(EntityPlayer player) {
        return player.field_70170_p.field_73011_w instanceof IZeroGDimension;
    }

    /** Air density relative to Earth's: Galacticraft's atmosphere density, none on airless worlds, 1 elsewhere. */
    static double airDensity(EntityPlayer player) {
        WorldProvider provider = player.field_70170_p.field_73011_w;
        if (provider != densityProvider.get()) {
            density = lookUpDensity(provider);
            densityProvider = new WeakReference<>(provider);
        }
        return density;
    }

    private static double lookUpDensity(WorldProvider provider) {
        if (!(provider instanceof IGalacticraftWorldProvider)) {
            return 1.0;
        }
        IGalacticraftWorldProvider world = (IGalacticraftWorldProvider) provider;
        if (world.hasNoAtmosphere()) {
            return 0.0;
        }
        CelestialBody body = world.getCelestialBody();
        if (body == null || body.atmosphere == null) {
            return 1.0;
        }
        return Math.max(0.0, Math.min(MAX_DENSITY, body.atmosphere.relativeDensity()));
    }
}
