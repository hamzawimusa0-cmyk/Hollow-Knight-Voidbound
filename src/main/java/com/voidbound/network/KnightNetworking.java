package com.voidbound.network;

import com.voidbound.VoidboundItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class KnightNetworking {
    private static final Set<UUID> ACTIVE_PLAYERS = new HashSet<>();

    private KnightNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(KnightFormRequestPayload.TYPE, KnightFormRequestPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(KnightFormStatePayload.TYPE, KnightFormStatePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(KnightFormRequestPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            UUID playerId = player.getUUID();

            if (payload.active()) {
                if (!isHoldingMask(player) || player.isDeadOrDying()) {
                    setActive(context.server(), playerId, false);
                    return;
                }
                setActive(context.server(), playerId, true);
            } else {
                setActive(context.server(), playerId, false);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer joiningPlayer = handler.player;
            for (UUID activeId : ACTIVE_PLAYERS) {
                ServerPlayNetworking.send(joiningPlayer,
                        new KnightFormStatePayload(activeId.toString(), true));
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                setActive(server, handler.player.getUUID(), false));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (UUID activeId : Set.copyOf(ACTIVE_PLAYERS)) {
                ServerPlayer player = server.getPlayerList().getPlayer(activeId);
                if (player == null || player.isDeadOrDying() || !isHoldingMask(player)) {
                    setActive(server, activeId, false);
                }
            }
        });

        // A newly registered server starts with no active transformations.
        ACTIVE_PLAYERS.clear();
    }

    private static boolean isHoldingMask(ServerPlayer player) {
        return player.getMainHandItem().is(VoidboundItems.HOLLOW_MASK)
                || player.getOffhandItem().is(VoidboundItems.HOLLOW_MASK);
    }

    private static void setActive(MinecraftServer server, UUID playerId, boolean active) {
        boolean changed = active ? ACTIVE_PLAYERS.add(playerId) : ACTIVE_PLAYERS.remove(playerId);
        if (!changed) {
            return;
        }

        KnightFormStatePayload update = new KnightFormStatePayload(playerId.toString(), active);
        for (ServerPlayer viewer : PlayerLookup.all(server)) {
            ServerPlayNetworking.send(viewer, update);
        }
    }
}
