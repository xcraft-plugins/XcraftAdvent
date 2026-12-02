package de.groovybyte.spigot.xcraftadvent.exception;

public final class NoActiveCalendarException extends CalendarException {
    /**
     * @param day requested calendar door
     */
    public NoActiveCalendarException(int day) {
        super("The player has no active calendar for door " + day);
    }
}
