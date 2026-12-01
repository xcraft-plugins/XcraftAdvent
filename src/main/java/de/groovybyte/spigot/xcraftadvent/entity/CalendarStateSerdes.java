package de.groovybyte.spigot.xcraftadvent.entity;

import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Serializes and deserializes calendar state bitmasks.
 */
public final class CalendarStateSerdes {

    private CalendarStateSerdes() {
    }

    /**
     * @return player UUID text for a state
     */
    public static String serializePlayerId(CalendarState state) {
        return state.getOwnerId().toString();
    }

    /**
     * @return player UUID text
     */
    public static String serializePlayerId(UUID playerId) {
        return playerId.toString();
    }

    /**
     * @return hexadecimal open-status text
     */
    public static int serializeOpenStatus(CalendarState state) {
        return state.getOpenStatus();
    }

    /**
     * @return deserialized in-memory state
     */
    public static CalendarState deserialize(Player owner, int openStatus) {
        return new CalendarState(owner, openStatus);
    }

    /**
     * @return parsed player UUID
     */
    public static UUID deserializePlayerId(String value) {
        return UUID.fromString(value);
    }

    /**
     * @return parsed hexadecimal open status
     */
    public static int deserializeOpenStatus(String value) {
        return Integer.parseUnsignedInt(value, 16);
    }
}
