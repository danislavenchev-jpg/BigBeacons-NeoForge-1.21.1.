package dev.dani.bigbeacons;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks clients that answered the optional Big Beacons capability handshake. */
public final class PlayerModdedState {
    private static final Set<UUID> MODDED_PLAYERS = ConcurrentHashMap.newKeySet();

    private PlayerModdedState() {}

    public static void markModded(UUID playerId) {
        MODDED_PLAYERS.add(playerId);
    }

    public static void remove(UUID playerId) {
        MODDED_PLAYERS.remove(playerId);
    }

    public static boolean hasMod(UUID playerId) {
        return MODDED_PLAYERS.contains(playerId);
    }
}