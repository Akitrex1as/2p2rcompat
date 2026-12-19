package p2rcompat.missile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

/** The missile in the world: placed and turned like Galacticraft's cargo rocket, drawn by MissileLook. */
final class MissileRender extends Render<EntityMissile> {

    MissileRender(RenderManager manager) {
        super(manager);
        field_76989_e = 0.5F;
    }

    @Override
    public ResourceLocation func_110775_a(EntityMissile entity) {
        return TextureMap.field_110575_b;
    }

    @Override
    public void func_76986_a(EntityMissile entity, double x, double y, double z, float yaw, float partialTicks) {
        float pitch = entity.field_70127_C + (entity.field_70125_A - entity.field_70127_C) * partialTicks;
        GlStateManager.func_179101_C();
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float) x, (float) y + entity.getRenderOffsetY(), (float) z);
        GlStateManager.func_179152_a(0.4F, 0.4F, 0.4F);
        GlStateManager.func_179114_b(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.func_179114_b(-pitch, 0.0F, 0.0F, 1.0F);
        GlStateManager.func_179103_j(Minecraft.func_71379_u() ? 7425 : 7424);
        MissileLook.draw(entity.shownWarhead());
        GlStateManager.func_179121_F();
        RenderHelper.func_74519_b();
    }
}
