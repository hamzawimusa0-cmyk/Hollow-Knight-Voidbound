package com.voidbound.network;

import com.voidbound.Voidbound;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record KnightHeavyLandingPayload(String playerId) implements CustomPacketPayload {
    public static final Type<KnightHeavyLandingPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Voidbound.MOD_ID, "knight_heavy_landing"));
    public static final StreamCodec<RegistryFriendlyByteBuf, KnightHeavyLandingPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, KnightHeavyLandingPayload::playerId,
                    KnightHeavyLandingPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
