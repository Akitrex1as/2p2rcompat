package net.irisshaders.iris.api.v0;

/** Demonica, which is not in the pack: only what Shaders asks it. */
public interface IrisApi {

    static IrisApi getInstance() {
        return null;
    }

    boolean isShaderPackInUse();
}
