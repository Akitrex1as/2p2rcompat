package net.minecraft.client.renderer.entity;

public abstract class Render<T extends net.minecraft.entity.Entity> {
    public float shadowSize;
    public Render(net.minecraft.client.renderer.entity.RenderManager a0) {}
    protected Render() {}
    public net.minecraft.util.ResourceLocation getEntityTexture(T a0) { return null; }
    public void doRender(T a0, double a1, double a2, double a3, float a4, float a5) { }
}
