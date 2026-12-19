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
        shadowSize = 0.5F;
    }

    @Override
    public ResourceLocation getEntityTexture(EntityMissile entity) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }

    @Override
    public void doRender(EntityMissile entity, double x, double y, double z, float yaw, float partialTicks) {
        float pitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;
        GlStateManager.disableRescaleNormal();
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y + entity.getRenderOffsetY(), (float) z);
        GlStateManager.scale(0.4F, 0.4F, 0.4F);
        GlStateManager.rotate(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-pitch, 0.0F, 0.0F, 1.0F);
        GlStateManager.shadeModel(Minecraft.isAmbientOcclusionEnabled() ? 7425 : 7424);
        MissileLook.draw(entity.shownWarhead());
        GlStateManager.popMatrix();
        RenderHelper.enableStandardItemLighting();
    }
}
