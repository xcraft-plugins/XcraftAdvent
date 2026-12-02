package de.groovybyte.spigot.xcraftadvent.exception.opening;

/**
 * Base exception for failures while opening a calendar door.
 */
public sealed abstract class CalendarOpenException extends DoorException
        permits DoorAlreadyOpenedException,
        DoorNotAvailableException,
        DoorNotFilledException,
        RewardInventoryException {

    protected final int day;

    protected CalendarOpenException(int day, String message) {
        super(message);
        this.day = day;
    }

    public int getDay() {
        return day;
    }
}
