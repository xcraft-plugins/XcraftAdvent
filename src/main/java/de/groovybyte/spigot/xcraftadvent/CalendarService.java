package de.groovybyte.spigot.xcraftadvent;

import de.groovybyte.spigot.xcraftadvent.datechecker.IDateChecker;
import de.groovybyte.spigot.xcraftadvent.entity.CalendarState;
import de.groovybyte.spigot.xcraftadvent.entity.DoorReward;
import de.groovybyte.spigot.xcraftadvent.exception.MissingPermissionException;
import de.groovybyte.spigot.xcraftadvent.exception.NoActiveCalendarException;
import de.groovybyte.spigot.xcraftadvent.exception.WrongGameModeException;
import de.groovybyte.spigot.xcraftadvent.exception.opening.CalendarOpenException;
import de.groovybyte.spigot.xcraftadvent.exception.opening.DoorAlreadyOpenedException;
import de.groovybyte.spigot.xcraftadvent.exception.opening.DoorNotAvailableException;
import de.groovybyte.spigot.xcraftadvent.exception.opening.DoorNotFilledException;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Coordinates calendar validation, rewards, logging, and state updates.
 */
public class CalendarService {

    private final CalendarRewards rewards;
    private final CalendarRepository calendarRepository;
    private final IDateChecker dateChecker;
    private final Logger logger;
    private final PluginConfiguration pluginConfiguration;

    public CalendarService(IServiceProvider services) {
        this.rewards = services.getRequiredService(CalendarRewards.class);
        this.calendarRepository = services.getRequiredService(CalendarRepository.class);
        this.dateChecker = services.getRequiredService(IDateChecker.class);
        this.logger = services.getRequiredService(Logger.class);
        this.pluginConfiguration = services.getRequiredService(PluginConfiguration.class);
    }

    /**
     * Opens a door and gives its configured reward.
     *
     * @param player player requesting the door
     * @param day    calendar day
     * @throws CalendarOpenException when validation or reward delivery fails
     */
    public void openDoor(Player player, int day)
            throws MissingPermissionException, CalendarOpenException,
            NoActiveCalendarException, WrongGameModeException {
        if (!Permissions.hasCalendarAccess(player) || !Permissions.canOpenDoors(player)) {
            throw new MissingPermissionException(player, Permissions.OPEN_CALENDAR_DOORS);
        }

        CalendarState state = calendarRepository.getCalendar(player)
                .orElseThrow(() -> new NoActiveCalendarException(day));
        if (!player.getGameMode().equals(GameMode.SURVIVAL)) {
            throw new WrongGameModeException();
        }
        if (!dateChecker.canOpenExistingCalendar()) {
            throw new DoorNotAvailableException(day);
        }
        if (day < 1 || day > 24) {
            throw new DoorNotAvailableException(day);
        }
        if (state.isOpen(day)) {
            throw new DoorAlreadyOpenedException(day);
        }
        if (day > dateChecker.getDayOfMonth()) {
            throw new DoorNotAvailableException(day);
        }

        DoorReward reward = rewards.get(day)
                .filter(doorReward -> !doorReward.isEmpty())
                .orElseThrow(() -> new DoorNotFilledException(day));

        reward.reward(player, pluginConfiguration.getFullInventoryAction());
        state.markOpened(day);
        logger.log(Level.INFO, player.getName() + " opened door " + day);
    }

    public void loadCalendar(Player player) throws MissingPermissionException {
        // Backward compatibility: accepts "calendar.ownAndShow" (combined,
        // 2.0.0-alpha2 JAR) OR "calendar.own" (split permission).
        if (Permissions.canOwnCalendar(player)) {
            calendarRepository.loadCalendar(player)
                    .thenAccept(calendar -> calendar.ifPresent(this::announceCalendarState));
        } else {
            throw new MissingPermissionException(player, Permissions.OWN_CALENDAR);
        }
    }

    public void unloadCalendar(Player player) {
        calendarRepository.unloadCalendar(player);
    }

    /**
     * Validates and resolves a player's active calendar for opening its view.
     *
     * @param player player requesting the view
     * @return active calendar state
     * @throws MissingPermissionException if calendar permissions are missing
     * @throws NoActiveCalendarException  if no calendar is active
     * @throws WrongGameModeException     if the player is not in Survival
     */
    public CalendarState openCalendar(Player player)
            throws MissingPermissionException, NoActiveCalendarException,
            WrongGameModeException {
        if (!Permissions.hasCalendarAccess(player)) {
            throw new MissingPermissionException(player, Permissions.OWN_AND_SHOW);
        }
        if (!dateChecker.canOpenExistingCalendar()) {
            throw new NoActiveCalendarException(0);
        }
        if (!player.getGameMode().equals(GameMode.SURVIVAL)) {
            throw new WrongGameModeException();
        }
        return calendarRepository.getCalendar(player)
                .orElseThrow(() -> new NoActiveCalendarException(0));
    }

    /**
     * Reminds the player about unopened doors and opens the calendar for them.
     */
    public void announceCalendarState(CalendarState calendarState) {
        if (calendarState == null) {
            return;
        }
        Player player = calendarState.getOwner();
        // Backward compatibility: accepts "calendar.ownAndShow" (combined,
        // 2.0.0-alpha2 JAR) OR "calendar.show" (split permission).
        if (Permissions.canShowCalendar(player)) {
            if (calendarState.hasClosedDoors(dateChecker.getDayOfMonth())) {
                Messages.notifyAboutUnopenedDoors(
                        player,
                        calendarState,
                        dateChecker.getDayOfMonth());

                if (player.getGameMode().equals(GameMode.SURVIVAL)) {
                    player.performCommand(XcraftAdvent.CALENDAR_COMMAND_LABEL);
                }
            }
        }
    }
}
