package de.groovybyte.spigot.xcraftadvent;

import de.groovybyte.spigot.xcraftadvent.service.CalendarLocationService;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

/**
 * Owns loading, saving, and refreshing the plugin YAML configuration.
 */
public class PluginConfiguration {

    public static final String ENABLE_INVENTORY_VIEW = "features.enableInventoryView";
    public static final String ENABLE_BLOCK_LOCATIONS = "features.enableBlockLocations";
    public static final String FULL_INVENTORY_ACTION = "rewards.fullInventoryAction";
    public static final String DEBUG_ENABLED = "debug.enabled";

    public enum FullInventoryAction {
        DROP_ITEMS,
        FAIL_OPENING
    }

    private final File file;
    private final YamlConfiguration configuration;

    public PluginConfiguration(File file) {
        this.file = file;
        this.configuration = YamlConfiguration.loadConfiguration(file);
    }

    public FileConfiguration getConfiguration() {
        return configuration;
    }

    /**
     * Loads the YAML file and refreshes calendar configuration services.
     *
     * @throws IOException                   if the file cannot be read
     * @throws InvalidConfigurationException if the YAML is malformed
     */
    public void load(IServiceProvider services)
            throws IOException, InvalidConfigurationException {
        configuration.load(file);
        configuration.addDefault(ENABLE_INVENTORY_VIEW, false);
        configuration.addDefault(ENABLE_BLOCK_LOCATIONS, false);
        configuration.addDefault(FULL_INVENTORY_ACTION,
                FullInventoryAction.FAIL_OPENING.name());
        configuration.addDefault(DEBUG_ENABLED, false);
        configuration.options().copyDefaults(true);
        save();
        services.getRequiredService(CalendarRewards.class).load(configuration);
        services.getRequiredService(CalendarLocationService.class).load(configuration);
    }

    /**
     * Writes the current configuration to disk.
     *
     * @throws IOException if the file cannot be written
     */
    public void save() throws IOException {
        configuration.save(file);
    }

    public boolean isInventoryViewEnabled() {
        return configuration.getBoolean(ENABLE_INVENTORY_VIEW, false);
    }

    public boolean isBlockLocationsEnabled() {
        return configuration.getBoolean(ENABLE_BLOCK_LOCATIONS, false);
    }

    public FullInventoryAction getFullInventoryAction() {
        String value = configuration.getString(
                FULL_INVENTORY_ACTION,
                FullInventoryAction.FAIL_OPENING.name());
        try {
            return FullInventoryAction.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return FullInventoryAction.FAIL_OPENING;
        }
    }

    public boolean isDebugEnabled() {
        return configuration.getBoolean(DEBUG_ENABLED, false);
    }
}
