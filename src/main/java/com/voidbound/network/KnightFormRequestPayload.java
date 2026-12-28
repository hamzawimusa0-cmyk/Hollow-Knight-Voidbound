package com.voidbound.network;

import com.voidbound.Voidbound;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record KnightFormRequestPayload(boolean active) implements CustomPacketPayload {
    public static final Type<KnightFormRequestPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Voidbound.MOD_ID, "knight_form_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, KnightFormRequestPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, KnightFormRequestPayload::active,
                    KnightFormRequestPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
