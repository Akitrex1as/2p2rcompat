package com.demonica.celeritas.terrain;

import net.minecraft.block.Block;
import net.minecraft.util.BlockRenderLayer;

/** Demonica, which is not in the pack: the layer a shader pack moves a block to. */
public class ShaderBlockContexts {

    public static BlockRenderLayer layerOverride(Block block) {
        return null;
    }
}
