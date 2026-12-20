package p2rcompat.shader;

import com.gtnewhorizons.angelica.glsm.GLStateManager;
import com.gtnewhorizons.angelica.glsm.states.FogState;
import net.coderbot.iris.gl.uniform.DynamicUniformHolder;
import net.coderbot.iris.gl.uniform.UniformUpdateFrequency;
import org.lwjgl.opengl.GL11;

/**
 * Hands the fog the game has set for the land, with all that mods made of it, to the shader programs; {@link PackEdits}
 * reads it. The programs that draw the land's fog run after the game has set it, so they get the numbers of this frame.
 * Only for Demonica: without it nothing touches this class.
 */
public final class GameFog {

    private GameFog() {
    }

    public static void addTo(DynamicUniformHolder uniforms) {
        uniforms.uniform1f(UniformUpdateFrequency.PER_FRAME, "p2rFogStart", () -> GLStateManager.getFogState().getStart());
        uniforms.uniform1f(UniformUpdateFrequency.PER_FRAME, "p2rFogEnd", () -> GLStateManager.getFogState().getEnd());
        uniforms.uniform1f(UniformUpdateFrequency.PER_FRAME, "p2rFogDensity", GameFog::density);
    }

    /** Zero for the usual fog from start to end: the number itself may be left over from water or another planet. */
    private static float density() {
        FogState fog = GLStateManager.getFogState();
        return fog.getFogMode() == GL11.GL_EXP ? fog.getDensity() : 0.0F;
    }
}
