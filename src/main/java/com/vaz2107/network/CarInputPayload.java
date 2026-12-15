package com.vaz2107.network;

import com.vaz2107.Vaz2107Mod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CarInputPayload(float forward, float sideways, boolean brake, boolean clutch) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CarInputPayload> TYPE =
            new CustomPacketPayload.Type<>(Vaz2107Mod.id("car_input"));

    public static final StreamCodec<ByteBuf, CarInputPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, CarInputPayload::forward,
            ByteBufCodecs.FLOAT, CarInputPayload::sideways,
            ByteBufCodecs.BOOL, CarInputPayload::brake,
            ByteBufCodecs.BOOL, CarInputPayload::clutch,
            CarInputPayload::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
