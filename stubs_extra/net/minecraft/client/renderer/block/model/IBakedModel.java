package net.minecraft.client.renderer.block.model;

public interface IBakedModel {
    default net.minecraft.client.renderer.block.model.ItemCameraTransforms func_177552_f() { return null; }
    default net.minecraft.client.renderer.texture.TextureAtlasSprite func_177554_e() { return null; }
    default boolean func_177555_b() { return false; }
    default boolean func_177556_c() { return false; }
    default java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> func_188616_a(net.minecraft.block.state.IBlockState a0, net.minecraft.util.EnumFacing a1, long a2) { return null; }
    default net.minecraft.client.renderer.block.model.ItemOverrideList func_188617_f() { return null; }
    default boolean func_188618_c() { return false; }
    default boolean isAmbientOcclusion(net.minecraft.block.state.IBlockState a0) { return false; }
    default org.apache.commons.lang3.tuple.Pair<? extends net.minecraft.client.renderer.block.model.IBakedModel, javax.vecmath.Matrix4f> handlePerspective(net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType a0) { return null; }
}
