package de.groovybyte.spigot.xcraftadvent.service;

import de.groovybyte.spigot.xcraftadvent.CalendarRewards;
import de.groovybyte.spigot.xcraftadvent.entity.BlockLocation;
import de.groovybyte.spigot.xcraftadvent.entity.DoorReward;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads and manages associations between physical blocks and calendar doors.
 */
public class CalendarLocationService {

    private final Map<BlockLocation, Integer> doorLocations = new HashMap<>();
    private final CalendarRewards rewards;

    public CalendarLocationService(CalendarRewards rewards) {
        this.rewards = rewards;
    }

    /**
     * Reloads physical block associations from the calendar configuration.
     */
    public void load(ConfigurationSection configuration) {
        doorLocations.clear();
        for (int day = 1; day <= 24; day++) {
            @SuppressWarnings("unchecked")
            List<Location> locations = (List<Location>) configuration
                    .getList("rewards.door" + day + ".locations");
            if (locations != null) {
                for (Location location : locations) {
                    associate(location, day);
                }
            }
        }
    }

    /**
     * Associates a block location with a door day.
     */
    public void associate(Location location, int day) {
        doorLocations.put(BlockLocation.fromLocation(location), day);
    }

    /**
     * Removes all block associations for a door day.
     */
    public void clear(int day) {
        doorLocations.entrySet().removeIf(entry -> entry.getValue() == day);
    }

    /**
     * @return true if a calendar door is associated with the block location
     */
    public boolean hasAssociation(BlockLocation location) {
        return doorLocations.containsKey(location);
    }

    /**
     * Writes block associations into a configuration section.
     *
     * @param configuration configuration receiving the associations
     */
    public void save(ConfigurationSection configuration) {
        for (int day = 1; day <= 24; day++) {
            int currentDay = day;
            List<Location> locations = new ArrayList<>();
            doorLocations.forEach((location, associatedDay) -> {
                if (associatedDay == currentDay) {
                    locations.add(location.toLocation());
                }
            });
            String key = "rewards.door" + day + ".locations";
            if (locations.isEmpty()) {
                configuration.set(key, null);
            } else {
                configuration.set(key, locations);
            }
        }
    }

    /**
     * Returns the door associated with a block location.
     */
    public DoorReward getDoor(BlockLocation location) {
        Integer day = doorLocations.get(location);
        if (day == null) {
            throw new IllegalArgumentException(
                    "No calendar door is associated with " + location);
        }
        return rewards.get(day).orElseThrow(
                () -> new IllegalStateException("Missing configured door " + day));
    }

    /**
     * @return number of currently associated block locations
     */
    public int getAssociationCount() {
        return doorLocations.size();
    }
}
