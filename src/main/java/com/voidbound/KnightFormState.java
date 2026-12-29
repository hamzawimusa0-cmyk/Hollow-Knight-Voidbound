package com.voidbound;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Side-local copy of the authoritative Knight form state.
 * The server owns gameplay state; clients mirror it from synced payloads.
 */
public final class KnightFormState {
    private static final Set<UUID> ACTIVE_PLAYERS = new HashSet<>();

    private KnightFormState() {
    }

    public static boolean isActive(UUID playerId) {
        return ACTIVE_PLAYERS.contains(playerId);
    }

    public static boolean setActive(UUID playerId, boolean active) {
        return active ? ACTIVE_PLAYERS.add(playerId) : ACTIVE_PLAYERS.remove(playerId);
    }

    public static Set<UUID> activePlayersSnapshot() {
        return Set.copyOf(ACTIVE_PLAYERS);
    }

    public static void clear() {
        ACTIVE_PLAYERS.clear();
    }
}
