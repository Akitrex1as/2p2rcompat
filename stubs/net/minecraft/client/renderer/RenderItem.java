package net.minecraft.client.renderer;

public class RenderItem implements net.minecraft.client.resources.IResourceManagerReloadListener {
    public net.minecraft.client.renderer.ItemModelMesher getItemModelMesher() { return null; }
    public void renderItemAndEffectIntoGUI(net.minecraft.item.ItemStack a0, int a1, int a2) { }
    public void renderItemAndEffectIntoGUI(net.minecraft.entity.EntityLivingBase a0, net.minecraft.item.ItemStack a1, int a2, int a3) { }
    public void renderModel(net.minecraft.client.renderer.block.model.IBakedModel a0, net.minecraft.item.ItemStack a1) { }
    public void renderModel(net.minecraft.client.renderer.block.model.IBakedModel a0, int a1) { }
    public void renderModel(net.minecraft.client.renderer.block.model.IBakedModel a0, int a1, net.minecraft.item.ItemStack a2) { }
}
