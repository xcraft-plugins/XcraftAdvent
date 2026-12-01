package de.groovybyte.spigot.xcraftadvent.exception.opening;

import de.groovybyte.spigot.xcraftadvent.exception.CalendarException;

/**
 * Base exception for failures involving an advent-calendar door.
 */
public sealed abstract class DoorException extends CalendarException
        permits CalendarOpenException {

    protected DoorException(String message) {
        super(message);
    }
}
