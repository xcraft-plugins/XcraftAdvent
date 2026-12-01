package de.groovybyte.spigot.xcraftadvent;

import de.groovybyte.spigot.xcraftadvent.entity.DoorReward;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Provides immutable rewards for calendar days.
 */
public class CalendarRewards {

    private final Map<Integer, DoorReward> rewards = new HashMap<>();

    /**
     * Replaces all rewards with new immutable instances loaded from a section.
     *
     * @param configuration calendar configuration section
     */
    public void load(ConfigurationSection configuration) {
        rewards.clear();
        for (int day = 1; day <= 24; day++) {
            rewards.put(day, DoorReward.load(day, configuration));
        }
    }

    /**
     * Returns the reward for a valid day.
     *
     * @param day calendar day
     * @return configured reward, or empty
     */
    public Optional<DoorReward> get(int day) {
        return day >= 1 && day <= 24
                ? Optional.ofNullable(rewards.get(day))
                : Optional.empty();
    }

    public Map<Integer, DoorReward> asMap() {
        return Collections.unmodifiableMap(rewards);
    }
}
