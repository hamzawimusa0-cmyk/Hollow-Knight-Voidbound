package com.voidbound.network;

import com.voidbound.Voidbound;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record KnightFormStatePayload(String playerId, boolean active) implements CustomPacketPayload {
    public static final Type<KnightFormStatePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Voidbound.MOD_ID, "knight_form_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, KnightFormStatePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, KnightFormStatePayload::playerId,
                    ByteBufCodecs.BOOL, KnightFormStatePayload::active,
                    KnightFormStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
