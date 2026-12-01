package de.groovybyte.spigot.xcraftadvent.exception.opening;

public final class DoorNotFilledException extends CalendarOpenException {
    /**
     * @param day unconfigured calendar door
     */
    public DoorNotFilledException(int day) {
        super(day, "Door " + day + " has no configured rewards");
    }
}
