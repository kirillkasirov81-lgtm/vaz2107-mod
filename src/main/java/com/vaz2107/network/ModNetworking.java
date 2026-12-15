package com.vaz2107.network;

import com.vaz2107.entity.Vaz2107Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModNetworking {
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                CarInputPayload.TYPE,
                CarInputPayload.STREAM_CODEC,
                ModNetworking::handleCarInput
        );
        registrar.playToServer(
                CarLightPayload.TYPE,
                CarLightPayload.STREAM_CODEC,
                ModNetworking::handleCarLight
        );
        registrar.playToServer(
                CarShiftPayload.TYPE,
                CarShiftPayload.STREAM_CODEC,
                ModNetworking::handleCarShift
        );
    }

    private static void handleCarInput(final CarInputPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.getVehicle() instanceof Vaz2107Entity car
                    && car.getControllingPassenger() == player) {
                car.setInputs(payload.forward(), payload.sideways(), payload.brake(), payload.clutch());
            }
        });
    }

    private static void handleCarLight(final CarLightPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.getVehicle() instanceof Vaz2107Entity car
                    && car.getControllingPassenger() == player) {
                car.handleAction(player, payload.action());
            }
        });
    }

    private static void handleCarShift(final CarShiftPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.getVehicle() instanceof Vaz2107Entity car
                    && car.getControllingPassenger() == player) {
                car.requestGearShift(player, payload.targetGear());
            }
        });
    }
}
