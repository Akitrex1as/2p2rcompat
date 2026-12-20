package net.coderbot.iris;

import net.coderbot.iris.pipeline.WorldRenderingPipeline;

/** Demonica, which is not in the pack: the methods ShaderPackMixin changes. */
public class Iris {

    private static boolean loadExternalShaderpack(String name) {
        return false;
    }

    private static WorldRenderingPipeline createPipeline(String dimensionName) {
        return null;
    }
    public static net.coderbot.iris.pipeline.PipelineManager getPipelineManager() { return null; }
}
