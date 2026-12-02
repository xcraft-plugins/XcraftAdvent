package de.groovybyte.spigot.xcraftadvent.exception.opening;

public final class DoorAlreadyOpenedException extends CalendarOpenException {
    /**
     * @param day opened calendar door
     */
    public DoorAlreadyOpenedException(int day) {
        super(day, "Door " + day + " has already been opened");
    }
}
