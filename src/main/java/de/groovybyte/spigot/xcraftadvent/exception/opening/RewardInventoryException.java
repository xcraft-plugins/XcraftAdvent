package de.groovybyte.spigot.xcraftadvent.exception.opening;

public final class RewardInventoryException extends CalendarOpenException {
    /**
     * @param day door whose reward could not be stored
     */
    public RewardInventoryException(int day) {
        super(day, "Door " + day + " cannot be delivered because the inventory is full");
    }
}
