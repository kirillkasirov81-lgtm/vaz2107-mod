package com.vaz2107.network;

import com.vaz2107.Vaz2107Mod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CarShiftPayload(byte targetGear) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CarShiftPayload> TYPE =
            new CustomPacketPayload.Type<>(Vaz2107Mod.id("car_shift"));

    public static final StreamCodec<ByteBuf, CarShiftPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, CarShiftPayload::targetGear,
            CarShiftPayload::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
