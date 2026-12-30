package com.voidbound;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import com.voidbound.network.KnightHeavyLandingPayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-authoritative recovery window after a very long Knight fall.
 * Tracks the fall across ticks as a fallback instead of relying only on
 * causeFallDamage, which can be bypassed by other landing conditions.
 */
public final class KnightLandingState {
    public static final float HEAVY_LANDING_DISTANCE = 7.0F;
    private static final int STUN_DURATION_TICKS = 20;
    private static final Map<UUID, Integer> STUNNED_PLAYERS = new ConcurrentHashMap<>();
    private static final Map<UUID, Float> MAX_FALL_DISTANCE = new ConcurrentHashMap<>();

    private KnightLandingState() {
    }

    public static void start(ServerPlayer player) {
        UUID id = player.getUUID();
        if (STUNNED_PLAYERS.putIfAbsent(id, STUN_DURATION_TICKS) == null) {
            player.setSprinting(false);
            player.setDeltaMovement(0.0, player.getDeltaMovement().y, 0.0);
            if (player.getServer() != null) {
                KnightHeavyLandingPayload payload = new KnightHeavyLandingPayload(id.toString());
                for (ServerPlayer viewer : PlayerLookup.all(player.serverLevel())) {
                    ServerPlayNetworking.send(viewer, payload);
                }
            }
        }
        MAX_FALL_DISTANCE.remove(id);
    }

    public static boolean isStunned(UUID playerId) {
        return STUNNED_PLAYERS.containsKey(playerId);
    }

    /**
     * Called once at the end of each server tick. Retaining the maximum
     * airborne fall distance means the landing is still detected even if
     * vanilla resets fallDistance during the landing tick.
     */
    public static void trackLandings(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            if (!KnightFormState.isActive(id) || player.isDeadOrDying()) {
                MAX_FALL_DISTANCE.remove(id);
                continue;
            }

            if (!player.onGround()) {
                MAX_FALL_DISTANCE.merge(id, player.fallDistance, Math::max);
                continue;
            }

            float maximum = MAX_FALL_DISTANCE.getOrDefault(id, 0.0F);
            MAX_FALL_DISTANCE.remove(id);
            if (maximum >= HEAVY_LANDING_DISTANCE && !isStunned(id)) {
                start(player);
            }
        }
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
        MAX_FALL_DISTANCE.remove(playerId);
    }
}
