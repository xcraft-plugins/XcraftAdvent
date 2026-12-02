package de.groovybyte.spigot.xcraftadvent;

import com.google.common.collect.ClassToInstanceMap;
import com.google.common.collect.MutableClassToInstanceMap;
import de.groovybyte.spigot.xcraftadvent.datechecker.DebugDateChecker;
import de.groovybyte.spigot.xcraftadvent.datechecker.DefaultDateChecker;
import de.groovybyte.spigot.xcraftadvent.datechecker.IDateChecker;
import de.groovybyte.spigot.xcraftadvent.listener.CalendarCommandExecutor;
import de.groovybyte.spigot.xcraftadvent.listener.ConnectionListener;
import de.groovybyte.spigot.xcraftadvent.listener.DoorLocationListener;
import de.groovybyte.spigot.xcraftadvent.listener.InventoryListener;
import de.groovybyte.spigot.xcraftadvent.service.CalendarLocationService;
import de.groovybyte.spigot.xcraftadvent.utils.PluginScheduler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class XcraftAdvent extends JavaPlugin implements IServiceProvider {

    public final static String CALENDAR_COMMAND_LABEL = PluginConstants.COMMAND_LABEL;

    private final ClassToInstanceMap<Object> services = MutableClassToInstanceMap.create();

    public XcraftAdvent() {
    }

    @Override
    public <S> @Nullable S getService(Class<? extends S> serviceType) {
        return services.getInstance(serviceType);
    }

    /**
     * Registers a service instance under its type. Listeners and other
     * components resolve their dependencies via {@link #getService}.
     */
    public <S> void registerService(Class<S> serviceType, S service) {
        services.putInstance(serviceType, service);
    }

    @Override
    public void onEnable() {
        registerService(Logger.class, getLogger());
        registerService(PluginScheduler.class, new PluginScheduler(this));

        File pluginFolder = this.getDataFolder();
        if (!pluginFolder.exists()) {
            pluginFolder.mkdirs();
        }

        CalendarRewards calendarRewards = new CalendarRewards();
        registerService(CalendarRewards.class, calendarRewards);
        CalendarLocationService locationService =
                new CalendarLocationService(calendarRewards);
        registerService(CalendarLocationService.class, locationService);
        PluginConfiguration pluginConfiguration = new PluginConfiguration(
                new File(pluginFolder, "calendar.cfg"));
        registerService(PluginConfiguration.class, pluginConfiguration);

        try {
            pluginConfiguration.load(this);
        } catch (IOException | org.bukkit.configuration.InvalidConfigurationException exception) {
            getLogger().log(Level.WARNING, "IO error with save-file while loading: {0}", exception.getLocalizedMessage());
        }

        registerService(IDateChecker.class,
                pluginConfiguration.isDebugEnabled()
                        ? new DebugDateChecker()
                        : new DefaultDateChecker());

        CalendarEditor calendarEditor = new CalendarEditor(this);
        registerService(CalendarEditor.class, calendarEditor);
        CalendarRepository calendarRepository = new CalendarRepository(this,
                new File(pluginFolder, "players.data"));
        registerService(CalendarRepository.class, calendarRepository);
        registerService(CalendarService.class, new CalendarService(this));

        try {
            calendarRepository.load();
        } catch (IOException exception) {
            getLogger().log(Level.WARNING, "IO error with save-file while loading: {0}", exception.getLocalizedMessage());
        }

        registerEventListener(new InventoryListener(this));
        registerEventListener(new ConnectionListener(this));
        registerEventListener(new DoorLocationListener(this));

        CalendarCommandExecutor commandExecutor = new CalendarCommandExecutor(this);
        Objects.requireNonNull(this.getCommand(CALENDAR_COMMAND_LABEL))
                .setExecutor(commandExecutor);
    }

    private <L extends Listener> void registerEventListener(L listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    @Override
    public void onDisable() {
        try {
            getRequiredService(PluginConfiguration.class).save();
            getRequiredService(CalendarRepository.class).save();
        } catch (IOException exception) {
            getLogger().log(Level.WARNING, "IO error with save-file while saving: {0}", exception.getLocalizedMessage());
        }
        services.clear();
    }
}
