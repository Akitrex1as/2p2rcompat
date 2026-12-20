package net.coderbot.iris.pipeline;

public abstract class DeferredWorldRenderingPipeline implements WorldRenderingPipeline {
    public boolean shouldOverrideShaders() { return false; }
}
