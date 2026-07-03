package net.hirukarogue.coordinatesbook.data;

import net.hirukarogue.coordinatesbook.CoordinatesBook;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record TPBookPlayerBind(UUID player) implements CustomPacketPayload {
    //registro do tipo de payload
    public static final CustomPacketPayload.Type<TPBookPlayerBind> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(CoordinatesBook.MODID, "owner"));

    //codec para o lugar registrado com nome e o mando para tp
    public static final StreamCodec<FriendlyByteBuf, TPBookPlayerBind> STREAM_CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeUUID(payload.player());
            },
            buffer -> new TPBookPlayerBind(buffer.readUUID())
    );

    //registro básico do tipo
    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

