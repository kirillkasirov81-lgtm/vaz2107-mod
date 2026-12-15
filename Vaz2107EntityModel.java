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

    // Transparent Glass Windows (rendered in separate translucent pass)
    private final ModelPart glass;

    // 3D Animated Controls & Cabin Details
    private final ModelPart wiperLeft;
    private final ModelPart wiperRight;
    private final ModelPart steeringWheel;
    private final ModelPart pedalClutch;
    private final ModelPart pedalBrake;
    private final ModelPart pedalGas;
    private final ModelPart gearShifter;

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

        this.glass = root.getChild("glass");

        this.wiperLeft = root.getChild("wiper_left");
        this.wiperRight = root.getChild("wiper_right");
        this.steeringWheel = root.getChild("steering_wheel");
        this.pedalClutch = root.getChild("pedal_clutch");
        this.pedalBrake = root.getChild("pedal_brake");
        this.pedalGas = root.getChild("pedal_gas");
        this.gearShifter = root.getChild("gear_shifter");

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

        // Main painted VAZ-2107 body
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                // Hood & front fenders
                .texOffs(0, 0).addBox(-14.0f, 10.0f, -30.0f, 28.0f, 7.0f, 17.0f)
                // Trunk & rear fenders
                .texOffs(0, 30).addBox(-14.0f, 10.0f, 15.0f, 28.0f, 7.0f, 14.0f)
                // Left & Right lower doors
                .texOffs(100, 0).addBox(12.0f, 10.0f, -13.0f, 2.0f, 8.0f, 28.0f)
                .texOffs(100, 0).addBox(-14.0f, 10.0f, -13.0f, 2.0f, 8.0f, 28.0f)
                // Roof
                .texOffs(100, 40).addBox(-12.5f, 0.0f, -11.0f, 25.0f, 2.0f, 25.0f)
                // A, B, C Pillars (thin classic Lada pillars)
                .texOffs(200, 0).addBox(11.5f, 2.0f, -12.5f, 1.5f, 8.0f, 1.8f)
                .texOffs(200, 0).addBox(-13.0f, 2.0f, -12.5f, 1.5f, 8.0f, 1.8f)
                .texOffs(200, 0).addBox(11.8f, 2.0f, 0.5f, 1.5f, 8.0f, 1.8f)
                .texOffs(200, 0).addBox(-13.3f, 2.0f, 0.5f, 1.5f, 8.0f, 1.8f)
                .texOffs(200, 0).addBox(11.5f, 2.0f, 12.0f, 1.8f, 8.0f, 3.0f)
                .texOffs(200, 0).addBox(-13.3f, 2.0f, 12.0f, 1.8f, 8.0f, 3.0f),
                PartPose.ZERO);

        // Bumpers, chassis floor, side moldings & exhaust pipe
        body.addOrReplaceChild("bumpers", CubeListBuilder.create()
                .texOffs(0, 104).addBox(-15.0f, 16.0f, -32.0f, 30.0f, 3.0f, 2.0f)
                .texOffs(0, 104).addBox(-15.0f, 16.0f, 29.0f, 30.0f, 3.0f, 2.0f)
                .texOffs(0, 112).addBox(-12.0f, 17.5f, -28.0f, 24.0f, 1.5f, 55.0f)
                // Side black rubber moldings
                .texOffs(0, 104).addBox(13.8f, 14.0f, -26.0f, 0.6f, 1.0f, 52.0f)
                .texOffs(0, 104).addBox(-14.4f, 14.0f, -26.0f, 0.6f, 1.0f, 52.0f)
                // Exhaust pipe
                .texOffs(176, 180).addBox(-9.5f, 18.2f, 27.0f, 2.0f, 2.0f, 5.5f),
                PartPose.ZERO);

        // Exterior details: side mirrors, door handles & license plates
        body.addOrReplaceChild("exterior_details", CubeListBuilder.create()
                // Left & right side mirrors
                .texOffs(0, 104).addBox(13.5f, 8.5f, -10.5f, 2.6f, 1.8f, 1.2f)
                .texOffs(0, 104).addBox(-16.1f, 8.5f, -10.5f, 2.6f, 1.8f, 1.2f)
                // Chrome door handles (4 doors)
                .texOffs(176, 180).addBox(13.8f, 11.4f, -3.5f, 0.7f, 0.8f, 2.4f)
                .texOffs(176, 180).addBox(-14.5f, 11.4f, -3.5f, 0.7f, 0.8f, 2.4f)
                .texOffs(176, 180).addBox(13.8f, 11.4f, 7.5f, 0.7f, 0.8f, 2.4f)
                .texOffs(176, 180).addBox(-14.5f, 11.4f, 7.5f, 0.7f, 0.8f, 2.4f)
                // Front & rear license plates
                .texOffs(204, 180).addBox(-3.5f, 16.4f, -32.3f, 7.0f, 2.2f, 0.5f)
                .texOffs(204, 180).addBox(-3.5f, 13.5f, 29.0f, 7.0f, 2.2f, 0.5f),
                PartPose.ZERO);

        // Iconic VAZ-2107 tall chrome radiator grille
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

        // Detailed Cabin Interior (Dashboard, Instrument Cluster, Center Console, Seats & Headrests, Rearview Mirror)
        body.addOrReplaceChild("interior", CubeListBuilder.create()
                // Main dashboard & instrument hood
                .texOffs(64, 210).addBox(-12.0f, 10.2f, -13.0f, 24.0f, 3.6f, 3.8f)
                .texOffs(0, 104).addBox(3.2f, 9.2f, -12.6f, 6.8f, 1.4f, 3.0f)
                // Glowing-style instrument gauge face on driver side
                .texOffs(176, 180).addBox(3.8f, 9.6f, -9.7f, 5.6f, 1.8f, 0.4f)
                // Steering column shaft
                .texOffs(0, 104).addBox(6.0f, 10.6f, -11.5f, 1.2f, 1.2f, 3.2f)
                // Center console tunnel
                .texOffs(64, 210).addBox(-2.0f, 13.8f, -12.0f, 4.0f, 3.8f, 14.0f)
                // Interior Rearview Mirror hanging from top of windshield
                .texOffs(0, 104).addBox(-0.4f, 2.0f, -11.4f, 0.8f, 1.4f, 0.8f)
                .texOffs(176, 180).addBox(-2.6f, 3.2f, -11.6f, 5.2f, 1.2f, 0.7f)
                // Front Left (Driver) Seat + Backrest + Headrest
                .texOffs(64, 210).addBox(2.5f, 14.8f, -6.0f, 8.5f, 2.6f, 6.5f)
                .texOffs(64, 210).addBox(2.5f, 8.5f, -0.5f, 8.5f, 6.5f, 1.8f)
                .texOffs(64, 210).addBox(4.5f, 6.2f, -0.3f, 4.5f, 2.2f, 1.4f)
                // Front Right (Passenger) Seat + Backrest + Headrest
                .texOffs(64, 210).addBox(-11.0f, 14.8f, -6.0f, 8.5f, 2.6f, 6.5f)
                .texOffs(64, 210).addBox(-11.0f, 8.5f, -0.5f, 8.5f, 6.5f, 1.8f)
                .texOffs(64, 210).addBox(-9.0f, 6.2f, -0.3f, 4.5f, 2.2f, 1.4f)
                // Rear Bench Seat + Backrest
                .texOffs(64, 210).addBox(-11.0f, 14.8f, 5.5f, 22.0f, 2.6f, 7.0f)
                .texOffs(64, 210).addBox(-11.0f, 8.5f, 11.5f, 22.0f, 6.5f, 2.0f),
                PartPose.ZERO);

        // Transparent Glass Windows (Windshield, Rear Window, Left & Right Side Windows)
        root.addOrReplaceChild("glass", CubeListBuilder.create()
                // Front windshield
                .texOffs(0, 210).addBox(-11.5f, 2.0f, -12.3f, 23.0f, 8.2f, 0.4f)
                // Rear window
                .texOffs(0, 210).addBox(-11.5f, 2.0f, 13.8f, 23.0f, 8.2f, 0.4f)
                // Left side windows
                .texOffs(0, 210).addBox(12.2f, 2.0f, -10.8f, 0.4f, 8.0f, 11.3f)
                .texOffs(0, 210).addBox(12.2f, 2.0f, 2.3f, 0.4f, 8.0f, 9.7f)
                // Right side windows
                .texOffs(0, 210).addBox(-12.6f, 2.0f, -10.8f, 0.4f, 8.0f, 11.3f)
                .texOffs(0, 210).addBox(-12.6f, 2.0f, 2.3f, 0.4f, 8.0f, 9.7f),
                PartPose.ZERO);

        // Animated 3D Steering Wheel (rotates when steering left/right!)
        root.addOrReplaceChild("steering_wheel", CubeListBuilder.create()
                // Top & bottom rim
                .texOffs(0, 104).addBox(-2.6f, -2.8f, -0.5f, 5.2f, 0.9f, 0.9f)
                .texOffs(0, 104).addBox(-2.6f, 1.9f, -0.5f, 5.2f, 0.9f, 0.9f)
                // Left & right rim
                .texOffs(0, 104).addBox(-3.0f, -2.1f, -0.5f, 0.9f, 4.2f, 0.9f)
                .texOffs(0, 104).addBox(2.1f, -2.1f, -0.5f, 0.9f, 4.2f, 0.9f)
                // Center horn pad & spokes
                .texOffs(0, 104).addBox(-2.2f, -0.4f, -0.4f, 4.4f, 0.8f, 0.8f)
                .texOffs(0, 104).addBox(-0.5f, 0.0f, -0.4f, 1.0f, 2.1f, 0.8f)
                .texOffs(176, 180).addBox(-0.9f, -0.9f, -0.6f, 1.8f, 1.8f, 1.0f),
                PartPose.offset(6.6f, 11.0f, -8.3f));

        // 3 Animated 3D Pedals in driver footwell (Clutch [C], Brake [S/Space], Gas [W])
        CubeListBuilder pedalBuilder = CubeListBuilder.create()
                .texOffs(176, 180).addBox(-0.4f, 0.0f, -0.3f, 0.8f, 2.2f, 0.5f)
                .texOffs(0, 104).addBox(-0.8f, 1.7f, -0.5f, 1.6f, 1.1f, 0.7f);
        root.addOrReplaceChild("pedal_clutch", pedalBuilder, PartPose.offset(8.8f, 14.0f, -11.2f));
        root.addOrReplaceChild("pedal_brake",  pedalBuilder, PartPose.offset(6.6f, 14.0f, -11.2f));
        root.addOrReplaceChild("pedal_gas",    pedalBuilder, PartPose.offset(4.4f, 14.0f, -11.2f));

        // Animated 3D Gear Shifter Lever on center console
        root.addOrReplaceChild("gear_shifter", CubeListBuilder.create()
                .texOffs(176, 180).addBox(-0.35f, -3.4f, -0.35f, 0.7f, 3.6f, 0.7f)
                .texOffs(0, 104).addBox(-0.75f, -4.3f, -0.75f, 1.5f, 1.2f, 1.5f),
                PartPose.offset(0.0f, 14.2f, -6.8f));

        // Articulated 3D Windshield Wipers mounted at bottom of windshield
        CubeListBuilder wiperBuilder = CubeListBuilder.create()
                .texOffs(0, 104).addBox(-0.45f, -6.2f, -0.35f, 0.9f, 6.4f, 0.6f);
        root.addOrReplaceChild("wiper_left", wiperBuilder, PartPose.offset(4.5f, 9.8f, -12.7f));
        root.addOrReplaceChild("wiper_right", wiperBuilder, PartPose.offset(-3.5f, 9.8f, -12.7f));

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

        // Animate steering wheel rotation with steering input
        this.steeringWheel.xRot = 0.25f;
        this.steeringWheel.zRot = -steer * 2.5f;

        // Animate 3 pedals (Clutch [C], Brake [S/Space], Gas [W])
        this.pedalClutch.xRot = entity.isClutchPressed() ? 0.45f : 0.0f;
        this.pedalBrake.xRot  = entity.isBraking() ? 0.45f : 0.0f;
        this.pedalGas.xRot    = entity.isGasPressed() ? 0.45f : 0.0f;

        // Animate gear shifter position for 1..5, N, R
        int gear = entity.isManualTransmission() ? entity.getCurrentGear() : 0;
        this.gearShifter.xRot = switch (gear) {
            case 1, 3, 5 -> -0.28f;
            case 2, 4, -1 -> 0.28f;
            default -> 0.0f;
        };
        this.gearShifter.zRot = switch (gear) {
            case 1, 2 -> 0.24f;
            case 5, -1 -> -0.24f;
            default -> 0.0f;
        };

        // Sweep 3D windshield wipers across glass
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
        this.glass.visible = false;
        setLampsVisible(false, false, false, false, false, false, false);

        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public void renderGlass(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay) {
        this.glass.visible = true;
        // Crystal-clear lightly tinted auto glass (alpha = 0x2E ~ 18% opacity)
        this.glass.render(poseStack, buffer, packedLight, packedOverlay, 0x2EBBDDFF);
        this.glass.visible = false;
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
