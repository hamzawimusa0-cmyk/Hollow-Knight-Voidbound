package com.voidbound.client;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;

public final class KnightClientState {
    private static final Set<UUID> ACTIVE_PLAYERS = new HashSet<>();
    private static final Map<UUID, Integer> LANDING_SEQUENCES = new HashMap<>();

    private KnightClientState() {
    }

    public static boolean isActive(UUID playerId) {
        return ACTIVE_PLAYERS.contains(playerId);
    }

    public static void setActive(UUID playerId, boolean active) {
        if (active) {
            ACTIVE_PLAYERS.add(playerId);
        } else {
            ACTIVE_PLAYERS.remove(playerId);
        }
    }

    public static void triggerHeavyLanding(UUID playerId) {
        LANDING_SEQUENCES.merge(playerId, 1, Integer::sum);
    }

    public static int landingSequence(UUID playerId) {
        return LANDING_SEQUENCES.getOrDefault(playerId, 0);
    }

    public static void clear() {
        ACTIVE_PLAYERS.clear();
        LANDING_SEQUENCES.clear();
    }
}
