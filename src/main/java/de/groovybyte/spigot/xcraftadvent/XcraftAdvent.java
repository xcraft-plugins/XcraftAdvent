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

    public final static boolean DEBUG = true;
    public final static String CALENDAR_COMMAND_LABEL = PluginConstants.COMMAND_LABEL;

    // TODO: ENABLE_COMMAND_CALENDAR_ANNOUNCEMENT — when enabled, /advent should display
    // a calendar announcement message (current date, doors remaining) instead of
    // opening the inventory GUI. The JAR had this flag hardcoded to false.
    // public final static boolean ENABLE_COMMAND_CALENDAR_ANNOUNCEMENT = false;

    // TODO: ENABLE_COMMAND_CALENDAR_VIEW — when enabled, /advent should use an
    // alternative calendar view implementation abstracted from the inventory GUI.
    // ICalendarView / InventoryCalendarView provide the concrete calendar view.
    // The JAR had this flag hardcoded to false.
    // public final static boolean ENABLE_COMMAND_CALENDAR_VIEW = false;

    private final ClassToInstanceMap<Object> services = MutableClassToInstanceMap.create();

    public XcraftAdvent() {
        registerService(IDateChecker.class, DEBUG
                ? new DebugDateChecker()
                : new DefaultDateChecker()
        );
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

        CalendarEditor calendarEditor = new CalendarEditor(this);
        registerService(CalendarEditor.class, calendarEditor);

        CalendarRepository calendarRepository = new CalendarRepository(this,
                new File(pluginFolder, "players.data"));
        registerService(CalendarRepository.class, calendarRepository);
        registerService(CalendarService.class, new CalendarService(this));

//        if (!DateChecker.isDecember()) {
//            this.log(Level.WARNING, "this month is not december, the plugin will be disabled");
//            this.getPluginLoader().disablePlugin(this);
//            return;
//        }
        try {
            pluginConfiguration.load(this);
            calendarRepository.load();
        } catch (IOException | org.bukkit.configuration.InvalidConfigurationException exception) {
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
