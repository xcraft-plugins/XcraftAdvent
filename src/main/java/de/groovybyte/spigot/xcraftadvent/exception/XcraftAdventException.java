package de.groovybyte.spigot.xcraftadvent.exception;

/**
 * Plugin-level base exception for expected XcraftAdvent failures.
 */
public sealed abstract class XcraftAdventException extends Exception
        permits CommandException, CalendarException {

    protected XcraftAdventException(String message) {
        super(message);
    }
}
