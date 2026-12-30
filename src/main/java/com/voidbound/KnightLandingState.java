package com.voidbound;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-authoritative recovery window after a very long Knight fall.
 * The client independently plays the matching GeckoLib landing animation.
 */
public final class KnightLandingState {
    public static final float HEAVY_LANDING_DISTANCE = 7.0F;
    private static final int STUN_DURATION_TICKS = 20;
    private static final Map<UUID, Integer> STUNNED_PLAYERS = new ConcurrentHashMap<>();

    private KnightLandingState() {
    }

    public static void start(ServerPlayer player) {
        STUNNED_PLAYERS.put(player.getUUID(), STUN_DURATION_TICKS);
        player.setSprinting(false);
        player.setDeltaMovement(0.0, player.getDeltaMovement().y, 0.0);
    }

    public static boolean isStunned(UUID playerId) {
        return STUNNED_PLAYERS.containsKey(playerId);
    }

    public static void tick(MinecraftServer server) {
        STUNNED_PLAYERS.replaceAll((playerId, ticks) -> ticks - 1);
        STUNNED_PLAYERS.entrySet().removeIf(entry -> {
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            return entry.getValue() <= 0 || player == null || player.isDeadOrDying();
        });
    }

    public static void clear(UUID playerId) {
        STUNNED_PLAYERS.remove(playerId);
    }
}
