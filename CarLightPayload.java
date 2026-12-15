package com.vaz2107.network;

import com.vaz2107.Vaz2107Mod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CarLightPayload(byte action) implements CustomPacketPayload {
    public static final byte ACTION_CYCLE_HEADLIGHTS = 1; // Off -> Low Beam -> High Beam -> Off
    public static final byte ACTION_TOGGLE_FOG_LIGHTS = 2;
    public static final byte ACTION_TOGGLE_LEFT_SIGNAL = 3;
    public static final byte ACTION_TOGGLE_RIGHT_SIGNAL = 4;
    public static final byte ACTION_TOGGLE_HAZARD = 5;
    public static final byte ACTION_TOGGLE_IGNITION = 6;   // Engine Start / Stop
    public static final byte ACTION_CYCLE_WIPERS = 7;      // Wipers: Off -> Manual -> Auto -> Off

    public static final CustomPacketPayload.Type<CarLightPayload> TYPE =
            new CustomPacketPayload.Type<>(Vaz2107Mod.id("car_light"));

    public static final StreamCodec<ByteBuf, CarLightPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, CarLightPayload::action,
            CarLightPayload::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
