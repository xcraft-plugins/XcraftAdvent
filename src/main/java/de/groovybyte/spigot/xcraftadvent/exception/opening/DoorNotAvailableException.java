package de.groovybyte.spigot.xcraftadvent.exception.opening;

public final class DoorNotAvailableException extends CalendarOpenException {
    /**
     * @param day unavailable calendar door
     */
    public DoorNotAvailableException(int day) {
        super(day, "Door " + day + " cannot be opened yet");
    }
}
