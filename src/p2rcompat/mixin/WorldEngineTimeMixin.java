package p2rcompat.mixin;

import micdoodle8.mods.galacticraft.core.util.JavaUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.TimeCommand;

/**
 * World Engine planets (Tau Ceti f, Proxima b...) asked on every getWorldTime() whether /time was the caller, by walking
 * the whole call stack. Sky, fog and the block-placing hook of GalaxySpace call it thousands of times a second: 6% of
 * the client and 11% of the server thread while chunks generated. A flag set by /time answers the same question.
 */
@Mixin(targets = "asmodeuscore.core.astronomy.dimension.world.worldengine.WE_WorldProviderSpace", remap = false)
public abstract class WorldEngineTimeMixin {

    @Redirect(method = "getWorldTime", at = @At(value = "INVOKE",
            target = "Lmicdoodle8/mods/galacticraft/core/util/JavaUtil;isCalledBy(Ljava/lang/Class;)Z"))
    private boolean p2rcompat$timeCommand(JavaUtil util, Class<?> caller) {
        return TimeCommand.running();
    }
}
