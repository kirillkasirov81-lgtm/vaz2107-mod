package com.vaz2107.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vaz2107.Vaz2107Mod;
import com.vaz2107.client.render.Vaz2107EntityRenderer;
import com.vaz2107.entity.Vaz2107Entity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class Vaz2107EntityModel extends EntityModel<Vaz2107Entity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Vaz2107Mod.id("vaz_2107"), "main");

    private static final float LIFT_MODEL_UNITS =
            (float) (Vaz2107Entity.MAX_LIFT_HEIGHT * 16.0 / Vaz2107EntityRenderer.MODEL_SCALE);

    private final ModelPart root;
    private final ModelPart[] wheels = new ModelPart[4];
    private final ModelPart jackSaddle;
    private final ModelPart jackColumn;
    private final ModelPart jackBase;

    // 3D Windshield Wipers
    private final ModelPart wiperLeft;
    private final ModelPart wiperRight;

    // Dedicated glowing lamp parts
    private final ModelPart lampHeadlights;
    private final ModelPart lampFogLights;
    private final ModelPart lampTaillights;
    private final ModelPart lampSignalLeft;
    private final ModelPart lampSignalRight;
    private final ModelPart beamLow;
    private final ModelPart beamHigh;
    private final ModelPart beamFog;

    public Vaz2107EntityModel(ModelPart root) {
        this.root = root;
        this.wheels[0] = root.getChild("wheel_fl");
        this.wheels[1] = root.getChild("wheel_fr");
        this.wheels[2] = root.getChild("wheel_rl");
        this.wheels[3] = root.getChild("wheel_rr");

        this.jackSaddle = root.getChild("jack_saddle");
        this.jackColumn = root.getChild("jack_column");
        this.jackBase = root.getChild("jack_base");

        this.wiperLeft = root.getChild("wiper_left");
        this.wiperRight = root.getChild("wiper_right");

        this.lampHeadlights = root.getChild("lamp_headlights");
        this.lampFogLights = root.getChild("lamp_fog_lights");
        this.lampTaillights = root.getChild("lamp_taillights");
        this.lampSignalLeft = root.getChild("lamp_signal_left");
        this.lampSignalRight = root.getChild("lamp_signal_right");
        this.beamLow = root.getChild("beam_low");
        this.beamHigh = root.getChild("beam_high");
        this.beamFog = root.getChild("beam_fog");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition root = meshDefinition.getRoot();

        // Main painted body
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-14.0f, 10.0f, -30.0f, 28.0f, 7.0f, 17.0f)
                .texOffs(0, 30).addBox(-14.0f, 10.0f, 15.0f, 28.0f, 7.0f, 14.0f)
                .texOffs(100, 0).addBox(12.0f, 10.0f, -13.0f, 2.0f, 8.0f, 28.0f)
                .texOffs(100, 0).addBox(-14.0f, 10.0f, -13.0f, 2.0f, 8.0f, 28.0f)
                .texOffs(100, 40).addBox(-12.5f, 0.0f, -11.0f, 25.0f, 2.0f, 24.0f)
                .texOffs(200, 0).addBox(11.0f, 2.0f, -13.0f, 2.0f, 8.0f, 2.0f)
                .texOffs(200, 0).addBox(-13.0f, 2.0f, -13.0f, 2.0f, 8.0f, 2.0f)
                .texOffs(200, 0).addBox(11.5f, 2.0f, 0.0f, 2.0f, 8.0f, 2.0f)
                .texOffs(200, 0).addBox(-13.5f, 2.0f, 0.0f, 2.0f, 8.0f, 2.0f)
                .texOffs(200, 0).addBox(11.0f, 2.0f, 11.0f, 2.0f, 8.0f, 4.0f)
                .texOffs(200, 0).addBox(-13.0f, 2.0f, 11.0f, 2.0f, 8.0f, 4.0f),
                PartPose.ZERO);

        body.addOrReplaceChild("bumpers", CubeListBuilder.create()
                .texOffs(0, 104).addBox(-15.0f, 16.0f, -32.0f, 30.0f, 3.0f, 2.0f)
                .texOffs(0, 104).addBox(-15.0f, 16.0f, 29.0f, 30.0f, 3.0f, 2.0f)
                .texOffs(0, 112).addBox(-12.0f, 17.0f, -28.0f, 24.0f, 2.0f, 55.0f),
                PartPose.ZERO);

        body.addOrReplaceChild("chrome_grille", CubeListBuilder.create()
                .texOffs(0, 180).addBox(-6.0f, 9.5f, -31.0f, 12.0f, 7.0f, 1.0f),
                PartPose.ZERO);

        body.addOrReplaceChild("headlights_base", CubeListBuilder.create()
                .texOffs(36, 180).addBox(-13.0f, 11.0f, -30.6f, 6.0f, 4.0f, 1.0f)
                .texOffs(36, 180).addBox(7.0f, 11.0f, -30.6f, 6.0f, 4.0f, 1.0f),
                PartPose.ZERO);

        body.addOrReplaceChild("foglights_base", CubeListBuilder.create()
                .texOffs(36, 180).addBox(-11.5f, 18.2f, -32.3f, 4.0f, 2.2f, 1.0f)
                .texOffs(36, 180).addBox(7.5f, 18.2f, -32.3f, 4.0f, 2.2f, 1.0f),
                PartPose.ZERO);

        body.addOrReplaceChild("taillights_base", CubeListBuilder.create()
                .texOffs(60, 180).addBox(-13.0f, 11.0f, 28.6f, 7.0f, 4.0f, 1.0f)
                .texOffs(60, 180).addBox(6.0f, 11.0f, 28.6f, 7.0f, 4.0f, 1.0f),
                PartPose.ZERO);

        body.addOrReplaceChild("glass", CubeListBuilder.create()
                .texOffs(0, 210).addBox(-11.0f, 2.0f, -12.5f, 22.0f, 8.0f, 1.0f)
                .texOffs(0, 210).addBox(-11.0f, 2.0f, 14.0f, 22.0f, 8.0f, 1.0f),
                PartPose.ZERO);

        body.addOrReplaceChild("interior", CubeListBuilder.create()
                .texOffs(64, 210).addBox(-12.0f, 10.5f, -13.0f, 24.0f, 4.0f, 4.0f)
                .texOffs(64, 210).addBox(4.0f, 8.5f, -9.2f, 5.0f, 5.0f, 1.0f)
                .texOffs(64, 210).addBox(2.0f, 14.0f, -6.5f, 9.0f, 3.0f, 6.0f)
                .texOffs(64, 210).addBox(2.0f, 8.0f, -1.5f, 9.0f, 6.0f, 2.0f)
                .texOffs(64, 210).addBox(-11.0f, 14.0f, -6.5f, 9.0f, 3.0f, 6.0f)
                .texOffs(64, 210).addBox(-11.0f, 8.0f, -1.5f, 9.0f, 6.0f, 2.0f)
                .texOffs(64, 210).addBox(-11.0f, 14.0f, 5.5f, 22.0f, 3.0f, 7.0f)
                .texOffs(64, 210).addBox(-11.0f, 8.0f, 11.5f, 22.0f, 6.0f, 2.0f),
                PartPose.ZERO);

        // Articulated 3D Windshield Wipers mounted at bottom of windshield (z = -12.9, y = 9.7)
        CubeListBuilder wiperBuilder = CubeListBuilder.create()
                .texOffs(0, 104).addBox(-0.5f, -6.2f, -0.4f, 1.0f, 6.4f, 0.7f);
        root.addOrReplaceChild("wiper_left", wiperBuilder, PartPose.offset(4.5f, 9.7f, -12.9f));
        root.addOrReplaceChild("wiper_right", wiperBuilder, PartPose.offset(-3.5f, 9.7f, -12.9f));

        // 4 Rotating Wheels
        CubeListBuilder wheelBuilder = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0f, -5.0f, -5.0f, 4.0f, 10.0f, 10.0f);

        root.addOrReplaceChild("wheel_fl", wheelBuilder, PartPose.offset(13.0f, 19.0f, -19.5f));
        root.addOrReplaceChild("wheel_fr", wheelBuilder, PartPose.offset(-13.0f, 19.0f, -19.5f));
        root.addOrReplaceChild("wheel_rl", wheelBuilder, PartPose.offset(13.0f, 19.0f, 19.5f));
        root.addOrReplaceChild("wheel_rr", wheelBuilder, PartPose.offset(-13.0f, 19.0f, 19.5f));

        // 3D Car Jack Stand underneath
        root.addOrReplaceChild("jack_saddle", CubeListBuilder.create()
                .texOffs(136, 180).addBox(-4.0f, 0.0f, -4.0f, 8.0f, 1.5f, 8.0f),
                PartPose.offset(0.0f, 18.8f, 0.0f));
        root.addOrReplaceChild("jack_column", CubeListBuilder.create()
                .texOffs(176, 180).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 4.0f, 4.0f),
                PartPose.offset(0.0f, 19.5f, 0.0f));
        root.addOrReplaceChild("jack_base", CubeListBuilder.create()
                .texOffs(136, 180).addBox(-6.0f, 0.0f, -6.0f, 12.0f, 1.5f, 12.0f),
                PartPose.offset(0.0f, 22.5f, 0.0f));

        // Emissive Lamp Lenses & Translucent Light Beams
        root.addOrReplaceChild("lamp_headlights", CubeListBuilder.create()
                .texOffs(204, 180).addBox(-11.5f, 11.1f, -30.8f, 4.5f, 3.8f, 0.5f)
                .texOffs(204, 180).addBox(7.0f, 11.1f, -30.8f, 4.5f, 3.8f, 0.5f),
                PartPose.ZERO);

        root.addOrReplaceChild("lamp_fog_lights", CubeListBuilder.create()
                .texOffs(204, 180).addBox(-11.5f, 18.2f, -32.5f, 4.0f, 2.2f, 0.5f)
                .texOffs(204, 180).addBox(7.5f, 18.2f, -32.5f, 4.0f, 2.2f, 0.5f),
                PartPose.ZERO);

        root.addOrReplaceChild("lamp_taillights", CubeListBuilder.create()
                .texOffs(224, 180).addBox(-13.0f, 12.2f, 29.3f, 7.0f, 2.8f, 0.5f)
                .texOffs(224, 180).addBox(6.0f, 12.2f, 29.3f, 7.0f, 2.8f, 0.5f),
                PartPose.ZERO);

        root.addOrReplaceChild("lamp_signal_left", CubeListBuilder.create()
                .texOffs(204, 200).addBox(11.5f, 11.0f, -30.8f, 2.0f, 4.0f, 1.2f)
                .texOffs(204, 200).addBox(6.0f, 11.0f, 29.3f, 7.0f, 1.3f, 0.5f),
                PartPose.ZERO);

        root.addOrReplaceChild("lamp_signal_right", CubeListBuilder.create()
                .texOffs(204, 200).addBox(-13.5f, 11.0f, -30.8f, 2.0f, 4.0f, 1.2f)
                .texOffs(204, 200).addBox(-13.0f, 11.0f, 29.3f, 7.0f, 1.3f, 0.5f),
                PartPose.ZERO);

        root.addOrReplaceChild("beam_low", CubeListBuilder.create()
                .texOffs(204, 220).addBox(-14.0f, 14.0f, -66.0f, 9.0f, 5.0f, 35.0f)
                .texOffs(204, 220).addBox(5.0f, 14.0f, -66.0f, 9.0f, 5.0f, 35.0f),
                PartPose.ZERO);

        root.addOrReplaceChild("beam_high", CubeListBuilder.create()
                .texOffs(204, 220).addBox(-16.0f, 12.0f, -108.0f, 12.0f, 7.5f, 77.0f)
                .texOffs(204, 220).addBox(4.0f, 12.0f, -108.0f, 12.0f, 7.5f, 77.0f),
                PartPose.ZERO);

        root.addOrReplaceChild("beam_fog", CubeListBuilder.create()
                .texOffs(204, 220).addBox(-17.0f, 19.0f, -58.0f, 34.0f, 3.5f, 26.0f),
                PartPose.ZERO);

        return LayerDefinition.create(meshDefinition, 256, 256);
    }

    @Override
    public void setupAnim(Vaz2107Entity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float rot = entity.getWheelRotation();
        float steer = entity.getSteerAngle();
        float lift = entity.getLiftProgress();
        boolean onJack = lift > 0.02f;

        for (int i = 0; i < 4; i++) {
            this.wheels[i].visible = entity.getWheelCode(i) > 0;
        }

        // Rear-wheel drive spin
        this.wheels[2].xRot = rot;
        this.wheels[3].xRot = rot;
        if (!onJack) {
            this.wheels[0].xRot = rot;
            this.wheels[1].xRot = rot;
        }

        this.wheels[0].yRot = steer;
        this.wheels[1].yRot = steer;

        // Sweep 3D windshield wipers across glass (-1.2 rad parked right -> +0.45 rad swept left)
        float wiperAngle = entity.getWiperAngle();
        float zSweep = -1.25f + wiperAngle * 1.65f;
        this.wiperLeft.zRot = zSweep;
        this.wiperRight.zRot = zSweep;

        // Car Jack animation
        this.jackSaddle.visible = onJack;
        this.jackColumn.visible = onJack;
        this.jackBase.visible = onJack;

        if (onJack) {
            float extraDrop = lift * LIFT_MODEL_UNITS;
            this.jackBase.y = 22.5f + extraDrop;
            this.jackColumn.yScale = (3.5f + extraDrop) / 4.0f;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        for (int i = 0; i < 4; i++) {
            this.wheels[i].visible = false;
        }
        setLampsVisible(false, false, false, false, false, false, false);

        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public void renderSingleWheel(Vaz2107Entity entity, int slot, PoseStack poseStack,
                                  VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        if (entity.getWheelCode(slot) <= 0) return;
        this.wheels[slot].visible = true;
        this.wheels[slot].render(poseStack, buffer, packedLight, packedOverlay, color);
        this.wheels[slot].visible = false;
    }

    public void renderGlowingLamps(Vaz2107Entity entity, float ageInTicks, PoseStack poseStack,
                                   VertexConsumer buffer, int fullBrightLight, int packedOverlay) {
        int headlightMode = entity.getHeadlightMode();
        boolean fogOn = entity.isFogLightsOn();
        boolean tailOn = headlightMode > 0 || fogOn || entity.isBraking();

        int signalMode = entity.getTurnSignalMode();
        boolean blinkPhase = ((int) (ageInTicks / 8.0f)) % 2 == 0;
        boolean leftSignalOn = blinkPhase && (signalMode == 1 || signalMode == 3);
        boolean rightSignalOn = blinkPhase && (signalMode == 2 || signalMode == 3);

        if (headlightMode > 0) {
            int hlColor = (headlightMode == 2) ? 0xFFFFFFFF : 0xDDF6F6E8;
            this.lampHeadlights.render(poseStack, buffer, fullBrightLight, packedOverlay, hlColor);
        }
        if (fogOn) {
            this.lampFogLights.render(poseStack, buffer, fullBrightLight, packedOverlay, 0xFFF8FAFF);
        }
        if (tailOn) {
            int redColor = entity.isBraking() ? 0xFFFF1818 : 0xCCBB1414;
            this.lampTaillights.render(poseStack, buffer, fullBrightLight, packedOverlay, redColor);
        }
        if (leftSignalOn) {
            this.lampSignalLeft.render(poseStack, buffer, fullBrightLight, packedOverlay, 0xFFFF9800);
        }
        if (rightSignalOn) {
            this.lampSignalRight.render(poseStack, buffer, fullBrightLight, packedOverlay, 0xFFFF9800);
        }
    }

    public void renderLightBeams(Vaz2107Entity entity, PoseStack poseStack,
                                 VertexConsumer buffer, int fullBrightLight, int packedOverlay) {
        int headlightMode = entity.getHeadlightMode();
        boolean fogOn = entity.isFogLightsOn();

        if (headlightMode == 1) {
            this.beamLow.render(poseStack, buffer, fullBrightLight, packedOverlay, 0x26FFFBE0);
        } else if (headlightMode == 2) {
            this.beamHigh.render(poseStack, buffer, fullBrightLight, packedOverlay, 0x34FFFFFF);
        }
        if (fogOn) {
            this.beamFog.render(poseStack, buffer, fullBrightLight, packedOverlay, 0x24F0F8FF);
        }
    }

    private void setLampsVisible(boolean hl, boolean fog, boolean tail, boolean sigL, boolean sigR,
                                 boolean bLow, boolean bHigh) {
        this.lampHeadlights.visible = hl;
        this.lampFogLights.visible = fog;
        this.lampTaillights.visible = tail;
        this.lampSignalLeft.visible = sigL;
        this.lampSignalRight.visible = sigR;
        this.beamLow.visible = bLow;
        this.beamHigh.visible = bHigh;
        this.beamFog.visible = false;
    }
}
