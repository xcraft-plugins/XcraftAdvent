package de.groovybyte.spigot.xcraftadvent.exception;

/**
 * Base exception for calendar-state failures.
 */
public non-sealed abstract class CalendarException extends XcraftAdventException {

    protected CalendarException(String message) {
        super(message);
    }
}
