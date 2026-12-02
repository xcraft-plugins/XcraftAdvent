package de.groovybyte.spigot.xcraftadvent.exception.opening;

import de.groovybyte.spigot.xcraftadvent.PluginConfiguration;

public final class RewardInventoryException extends CalendarOpenException {
    private final PluginConfiguration.FullInventoryAction action;

    /**
     * @param day door whose reward could not be stored
     */
    public RewardInventoryException(int day, PluginConfiguration.FullInventoryAction action) {
        super(day, "Door " + day + " cannot be delivered because the inventory is full");
        this.action = action;
    }

    public PluginConfiguration.FullInventoryAction getAction() {
        return action;
    }
}
