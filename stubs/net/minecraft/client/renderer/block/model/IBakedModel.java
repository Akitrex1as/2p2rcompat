package net.minecraft.client.renderer.block.model;

public interface IBakedModel {
    default net.minecraft.client.renderer.block.model.ItemCameraTransforms getItemCameraTransforms() { return null; }
    default net.minecraft.client.renderer.texture.TextureAtlasSprite getParticleTexture() { return null; }
    default boolean isAmbientOcclusion() { return false; }
    default boolean isGui3d() { return false; }
    default java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> getQuads(net.minecraft.block.state.IBlockState a0, net.minecraft.util.EnumFacing a1, long a2) { return null; }
    default net.minecraft.client.renderer.block.model.ItemOverrideList getOverrides() { return null; }
    default boolean isBuiltInRenderer() { return false; }
    default org.apache.commons.lang3.tuple.Pair handlePerspective(net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType a0) { return null; }
    default boolean isAmbientOcclusion(net.minecraft.block.state.IBlockState a0) { return false; }
}
