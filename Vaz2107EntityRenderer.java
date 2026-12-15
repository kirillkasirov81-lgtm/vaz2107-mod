package com.vaz2107.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.vaz2107.Vaz2107Mod;
import com.vaz2107.client.model.Vaz2107EntityModel;
import com.vaz2107.entity.Vaz2107Entity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class Vaz2107EntityRenderer extends EntityRenderer<Vaz2107Entity> {
    public static final float MODEL_SCALE = 1.42f;
    private static final ResourceLocation BODY_TEXTURE = Vaz2107Mod.id("textures/entity/vaz_2107.png");

    private static final ResourceLocation[] WHEEL_TEXTURES = new ResourceLocation[]{
            null,
            Vaz2107Mod.id("textures/entity/wheel_summer_vossen.png"),
            Vaz2107Mod.id("textures/entity/wheel_summer_bbs_gold.png"),
            Vaz2107Mod.id("textures/entity/wheel_summer_ssr_white.png"),
            Vaz2107Mod.id("textures/entity/wheel_summer_chrome_dish.png"),
            Vaz2107Mod.id("textures/entity/wheel_winter_vossen.png"),
            Vaz2107Mod.id("textures/entity/wheel_winter_bbs_gold.png"),
            Vaz2107Mod.id("textures/entity/wheel_winter_ssr_white.png"),
            Vaz2107Mod.id("textures/entity/wheel_winter_chrome_dish.png")
    };

    private final Vaz2107EntityModel model;

    public Vaz2107EntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.85f;
        this.model = new Vaz2107EntityModel(context.bakeLayer(Vaz2107EntityModel.LAYER_LOCATION));
    }

    @Override
    public boolean shouldRender(Vaz2107Entity entity, Frustum camera, double camX, double camY, double camZ) {
        return super.shouldRender(entity, camera, camX, camY, camZ)
                || camera.isVisible(entity.getBoundingBox().inflate(4.5, 1.5, 4.5));
    }

    @Override
    public void render(Vaz2107Entity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - entityYaw));
        poseStack.scale(-MODEL_SCALE, -MODEL_SCALE, MODEL_SCALE);
        poseStack.translate(0.0f, -1.501f, 0.0f);

        float ageInTicks = entity.tickCount + partialTick;
        this.model.setupAnim(entity, 0.0f, 0.0f, ageInTicks, 0.0f, 0.0f);

        VertexConsumer bodyConsumer = buffer.getBuffer(this.model.renderType(BODY_TEXTURE));
        this.model.renderToBuffer(poseStack, bodyConsumer, packedLight, OverlayTexture.NO_OVERLAY);

        for (int slot = 0; slot < 4; slot++) {
            int code = entity.getWheelCode(slot);
            if (code >= 1 && code < WHEEL_TEXTURES.length) {
                VertexConsumer wheelConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(WHEEL_TEXTURES[code]));
                this.model.renderSingleWheel(entity, slot, poseStack, wheelConsumer,
                        packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            }
        }

        // Render semi-transparent car windows (windshield, rear & side glass)
        VertexConsumer glassConsumer = buffer.getBuffer(RenderType.entityTranslucentCull(BODY_TEXTURE));
        this.model.renderGlass(poseStack, glassConsumer, packedLight, OverlayTexture.NO_OVERLAY);

        VertexConsumer lampConsumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(BODY_TEXTURE));
        this.model.renderGlowingLamps(entity, ageInTicks, poseStack, lampConsumer,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

        VertexConsumer beamConsumer = buffer.getBuffer(RenderType.entityTranslucent(BODY_TEXTURE));
        this.model.renderLightBeams(entity, poseStack, beamConsumer,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Vaz2107Entity entity) {
        return BODY_TEXTURE;
    }
}
