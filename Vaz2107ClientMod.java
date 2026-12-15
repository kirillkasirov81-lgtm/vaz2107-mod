package com.vaz2107.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.vaz2107.Vaz2107Mod;
import com.vaz2107.client.gui.GearboxScreen;
import com.vaz2107.client.gui.WindshieldAndDashboardOverlay;
import com.vaz2107.client.model.Vaz2107EntityModel;
import com.vaz2107.client.render.Vaz2107EntityRenderer;
import com.vaz2107.entity.Vaz2107Entity;
import com.vaz2107.network.CarInputPayload;
import com.vaz2107.network.CarLightPayload;
import com.vaz2107.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public class Vaz2107ClientMod {
    public static final String KEY_CATEGORY = "key.categories.vaz2107";

    // Engine, Gearbox, Clutch & Wipers
    public static final KeyMapping KEY_IGNITION = new KeyMapping(
            "key.vaz2107.ignition", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, KEY_CATEGORY);
    public static final KeyMapping KEY_CLUTCH = new KeyMapping(
            "key.vaz2107.clutch", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, KEY_CATEGORY);
    public static final KeyMapping KEY_GEARBOX = new KeyMapping(
            "key.vaz2107.gearbox", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, KEY_CATEGORY);
    public static final KeyMapping KEY_WIPERS = new KeyMapping(
            "key.vaz2107.wipers", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KEY_CATEGORY);

    // Lighting & Turn Signals
    public static final KeyMapping KEY_HEADLIGHTS = new KeyMapping(
            "key.vaz2107.headlights", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, KEY_CATEGORY);
    public static final KeyMapping KEY_FOG_LIGHTS = new KeyMapping(
            "key.vaz2107.fog_lights", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KEY_CATEGORY);
    public static final KeyMapping KEY_LEFT_SIGNAL = new KeyMapping(
            "key.vaz2107.left_signal", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, KEY_CATEGORY);
    public static final KeyMapping KEY_RIGHT_SIGNAL = new KeyMapping(
            "key.vaz2107.right_signal", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, KEY_CATEGORY);
    public static final KeyMapping KEY_HAZARD = new KeyMapping(
            "key.vaz2107.hazard", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, KEY_CATEGORY);

    @EventBusSubscriber(modid = Vaz2107Mod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.VAZ_2107.get(), Vaz2107EntityRenderer::new);
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(Vaz2107EntityModel.LAYER_LOCATION, Vaz2107EntityModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(KEY_IGNITION);
            event.register(KEY_CLUTCH);
            event.register(KEY_GEARBOX);
            event.register(KEY_WIPERS);
            event.register(KEY_HEADLIGHTS);
            event.register(KEY_FOG_LIGHTS);
            event.register(KEY_LEFT_SIGNAL);
            event.register(KEY_RIGHT_SIGNAL);
            event.register(KEY_HAZARD);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                // Free up the R key if any other mapping uses it so R is dedicated to the Gearbox
                Minecraft mc = Minecraft.getInstance();
                for (KeyMapping mapping : mc.options.keyMappings) {
                    if (mapping != KEY_GEARBOX && mapping.getKey().getValue() == GLFW.GLFW_KEY_R) {
                        mapping.setKey(InputConstants.UNKNOWN);
                    }
                }
                KeyMapping.resetMapping();
            });
        }
    }

    @EventBusSubscriber(modid = Vaz2107Mod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class GameBusEvents {
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player != null && player.getVehicle() instanceof Vaz2107Entity car
                    && car.getControllingPassenger() == player) {

                long win = mc.getWindow().getWindow();
                int clutchKey = KEY_CLUTCH.getKey().getValue();
                boolean clutchDown = clutchKey != InputConstants.UNKNOWN.getValue()
                        && InputConstants.isKeyDown(win, clutchKey);

                float forward = 0.0f;
                float sideways = 0.0f;
                boolean brake = false;

                // Read WASD & Space directly from GLFW so driving always works reliably
                if (mc.screen == null || mc.screen instanceof GearboxScreen) {
                    int upKey = mc.options.keyUp.getKey().getValue();
                    int downKey = mc.options.keyDown.getKey().getValue();
                    int leftKey = mc.options.keyLeft.getKey().getValue();
                    int rightKey = mc.options.keyRight.getKey().getValue();
                    int jumpKey = mc.options.keyJump.getKey().getValue();

                    if (upKey != InputConstants.UNKNOWN.getValue() && InputConstants.isKeyDown(win, upKey)) forward += 1.0f;
                    if (downKey != InputConstants.UNKNOWN.getValue() && InputConstants.isKeyDown(win, downKey)) forward -= 1.0f;
                    if (leftKey != InputConstants.UNKNOWN.getValue() && InputConstants.isKeyDown(win, leftKey)) sideways += 1.0f;
                    if (rightKey != InputConstants.UNKNOWN.getValue() && InputConstants.isKeyDown(win, rightKey)) sideways -= 1.0f;
                    brake = jumpKey != InputConstants.UNKNOWN.getValue() && InputConstants.isKeyDown(win, jumpKey);
                }

                car.setClientInputs(forward, sideways, brake, clutchDown);
                PacketDistributor.sendToServer(new CarInputPayload(forward, sideways, brake, clutchDown));

                while (KEY_IGNITION.consumeClick()) {
                    PacketDistributor.sendToServer(new CarLightPayload(CarLightPayload.ACTION_TOGGLE_IGNITION));
                }
                while (KEY_WIPERS.consumeClick()) {
                    PacketDistributor.sendToServer(new CarLightPayload(CarLightPayload.ACTION_CYCLE_WIPERS));
                }
                while (KEY_GEARBOX.consumeClick()) {
                    if (car.isManualTransmission()) {
                        if (mc.screen instanceof GearboxScreen) {
                            mc.setScreen(null);
                        } else if (mc.screen == null) {
                            mc.setScreen(new GearboxScreen(car));
                        }
                    }
                }
                while (KEY_HEADLIGHTS.consumeClick()) {
                    PacketDistributor.sendToServer(new CarLightPayload(CarLightPayload.ACTION_CYCLE_HEADLIGHTS));
                }
                while (KEY_FOG_LIGHTS.consumeClick()) {
                    PacketDistributor.sendToServer(new CarLightPayload(CarLightPayload.ACTION_TOGGLE_FOG_LIGHTS));
                }
                while (KEY_LEFT_SIGNAL.consumeClick()) {
                    PacketDistributor.sendToServer(new CarLightPayload(CarLightPayload.ACTION_TOGGLE_LEFT_SIGNAL));
                }
                while (KEY_RIGHT_SIGNAL.consumeClick()) {
                    PacketDistributor.sendToServer(new CarLightPayload(CarLightPayload.ACTION_TOGGLE_RIGHT_SIGNAL));
                }
                while (KEY_HAZARD.consumeClick()) {
                    PacketDistributor.sendToServer(new CarLightPayload(CarLightPayload.ACTION_TOGGLE_HAZARD));
                }
            }
        }

        @SubscribeEvent
        public static void onRenderGui(RenderGuiEvent.Post event) {
            WindshieldAndDashboardOverlay.render(event.getGuiGraphics());
        }
    }
}
