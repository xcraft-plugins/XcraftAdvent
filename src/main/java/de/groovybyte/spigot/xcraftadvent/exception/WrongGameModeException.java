package de.groovybyte.spigot.xcraftadvent.exception;

/**
 * Indicates that a calendar action was attempted outside Survival mode.
 */
public final class WrongGameModeException extends CalendarException {
    public WrongGameModeException() {
        super("The player must be in Survival game mode");
    }
}
