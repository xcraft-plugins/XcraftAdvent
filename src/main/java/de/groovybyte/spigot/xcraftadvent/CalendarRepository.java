package de.groovybyte.spigot.xcraftadvent;

import de.groovybyte.spigot.xcraftadvent.datechecker.IDateChecker;
import de.groovybyte.spigot.xcraftadvent.entity.CalendarState;
import de.groovybyte.spigot.xcraftadvent.entity.CalendarStateSerdes;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Calendar repository backed by in-memory player state and a data file.
 *
 * <p>The load/unload work is scheduled on the Bukkit main thread instead of
 * a worker pool: creating the calendar inventories is not thread-safe, and
 * the manager already keeps its state in memory (no blocking IO involved).
 */
public class CalendarRepository {

    protected final Logger logger;
    protected final JavaPlugin plugin;
    protected final IDateChecker dateChecker;
    protected final File saveFile;
    protected final Map<UUID, Integer> data = new ConcurrentHashMap<>(128);
    protected final Map<UUID, CalendarState> activePlayers = new ConcurrentHashMap<>(32);

    public CalendarRepository(IServiceProvider services, File saveFile) {
        this.dateChecker = services.getRequiredService(IDateChecker.class);
        this.logger = services.getRequiredService(Logger.class);
        this.plugin = services.getRequiredService(JavaPlugin.class);
        this.saveFile = saveFile;
    }

    /**
     * Loads persisted opened-door bitmasks.
     *
     * @throws IOException if the player data file cannot be read
     */
    public void load() throws IOException {
        long startTime = System.currentTimeMillis();
        data.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(saveFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int split = line.indexOf(':');
                if (line.isEmpty() || split == -1) {
                    continue;
                }
                data.put(
                        CalendarStateSerdes.deserializePlayerId(line.substring(0, split)),
                        CalendarStateSerdes.deserializeOpenStatus(line.substring(split + 1)));
            }
        }
        logger.log(Level.INFO,
                "Loaded (" + data.size() + " players) in "
                        + (System.currentTimeMillis() - startTime) + "ms");
    }

    /**
     * Saves active and previously persisted calendar states.
     *
     * @throws IOException if the player data file cannot be written
     */
    public void save() throws IOException {
        saveSnapshot(createSnapshot());
    }

    private Map<UUID, Integer> createSnapshot() {
        Map<UUID, Integer> snapshot = new HashMap<>(data);
        activePlayers.forEach((playerId, calendar) ->
                snapshot.put(playerId, calendar.getOpenStatus()));
        return snapshot;
    }

    private void saveSnapshot(Map<UUID, Integer> snapshot) throws IOException {
        long startTime = System.currentTimeMillis();
        try (FileWriter writer = new FileWriter(saveFile, false)) {
            for (Map.Entry<UUID, Integer> entry : snapshot.entrySet()) {
                writer.write(String.format("%s:%x\n",
                        CalendarStateSerdes.serializePlayerId(entry.getKey()),
                        entry.getValue()));
            }
        }
        logger.log(Level.INFO,
                "Saved (" + snapshot.size() + " players) in "
                        + (System.currentTimeMillis() - startTime) + "ms");
    }

    /**
     * Returns a player's active calendar state.
     *
     * @param player player to look up
     * @return active state, or empty
     */
    public Optional<CalendarState> getCalendar(Player player) {
        return activePlayers.containsKey(player.getUniqueId())
                ? Optional.of(activePlayers.get(player.getUniqueId()))
                : Optional.empty();
    }

    /**
     * Loads and activates a player's calendar on the Bukkit main thread.
     *
     * @param player player to connect
     * @return future containing the calendar or empty
     */
    public CompletableFuture<Optional<CalendarState>> loadCalendar(Player player) {
        CompletableFuture<Optional<CalendarState>> future = new CompletableFuture<>();
        plugin.getServer().getScheduler().runTask(plugin,
                () -> future.complete(connectCalendar(player)));
        return future;
    }

    /**
     * Disconnects a player's calendar and schedules persistence.
     *
     * @param player player to disconnect
     * @return future containing the removed calendar or empty
     */
    public CompletableFuture<Optional<CalendarState>> unloadCalendar(Player player) {
        CompletableFuture<Optional<CalendarState>> future = new CompletableFuture<>();
        plugin.getServer().getScheduler().runTask(plugin,
                () -> future.complete(disconnectCalendar(player)));
        return future;
    }


    /**
     * Activates a player's calendar if the date checker permits it.
     *
     * @param player player joining
     * @return active calendar, or empty
     */
    public Optional<CalendarState> connectCalendar(Player player) {
        if (!dateChecker.canOpenExistingCalendar()) {
            return Optional.empty();
        }
        if (activePlayers.containsKey(player.getUniqueId())) {
            return Optional.of(activePlayers.get(player.getUniqueId()));
        }
        UUID playerId = player.getUniqueId();
        if (data.containsKey(playerId)
                || dateChecker.canCreateNewCalendar()) {
            CalendarState calendar = CalendarStateSerdes.deserialize(
                    player, data.getOrDefault(playerId, 0));
            activePlayers.put(playerId, calendar);
            return Optional.of(calendar);
        }
        return Optional.empty();
    }

    /**
     * Creates calendar state from persisted open-status data.
     *
     * @param player owner
     * @return new state
     */
    public CalendarState getNewCalendar(Player player) {
        return CalendarStateSerdes.deserialize(player,
                data.getOrDefault(player.getUniqueId(), 0));
    }

    /**
     * Deactivates a player's calendar and schedules persistence.
     *
     * @param player player leaving
     * @return removed calendar, or empty
     */
    public Optional<CalendarState> disconnectCalendar(Player player) {
        UUID playerId = player.getUniqueId();
        CalendarState calendar = activePlayers.remove(playerId);
        if (calendar != null) {
            data.put(playerId, calendar.getOpenStatus());
            Map<UUID, Integer> snapshot = createSnapshot();
            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                try {
                    saveSnapshot(snapshot);
                } catch (IOException exception) {
                    logger.log(Level.WARNING,
                            "IO error with save-file while saving: {0}",
                            exception.getLocalizedMessage());
                }
            });
        }
        return Optional.ofNullable(calendar);
    }
}
