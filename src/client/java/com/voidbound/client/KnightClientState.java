package com.voidbound.client;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class KnightClientState {
    private static final Set<UUID> ACTIVE_PLAYERS = new HashSet<>();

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

    public static void clear() {
        ACTIVE_PLAYERS.clear();
    }
}
