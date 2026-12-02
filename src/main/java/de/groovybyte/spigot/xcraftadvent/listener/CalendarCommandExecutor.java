package de.groovybyte.spigot.xcraftadvent.listener;

import de.groovybyte.spigot.xcraftadvent.*;
import de.groovybyte.spigot.xcraftadvent.datechecker.IDateChecker;
import de.groovybyte.spigot.xcraftadvent.entity.BlockLocation;
import de.groovybyte.spigot.xcraftadvent.entity.CalendarState;
import de.groovybyte.spigot.xcraftadvent.entity.DoorReward;
import de.groovybyte.spigot.xcraftadvent.exception.XcraftAdventException;
import de.groovybyte.spigot.xcraftadvent.exception.opening.RewardInventoryException;
import de.groovybyte.spigot.xcraftadvent.service.CalendarLocationService;
import de.groovybyte.spigot.xcraftadvent.utils.PluginScheduler;
import de.groovybyte.spigot.xcraftadvent.view.InventoryCalendarView;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CalendarCommandExecutor implements CommandExecutor {

    protected final Logger logger;
    protected final CalendarRewards rewards;
    protected final CalendarEditor editor;
    protected final CalendarLocationService locations;
    protected final IDateChecker dateChecker;
    protected final PluginScheduler scheduler;
    protected final CalendarRepository calendarRepository;
    protected final CalendarService calendarService;
    protected final PluginConfiguration pluginConfiguration;
    protected final IServiceProvider services;

    public CalendarCommandExecutor(IServiceProvider services) {
        this.services = services;
        this.logger = services.getRequiredService(Logger.class);
        this.scheduler = services.getRequiredService(PluginScheduler.class);
        this.rewards = services.getRequiredService(CalendarRewards.class);
        this.editor = services.getRequiredService(CalendarEditor.class);
        this.locations = services.getRequiredService(CalendarLocationService.class);
        this.dateChecker = services.getRequiredService(IDateChecker.class);
        this.calendarRepository = services.getRequiredService(CalendarRepository.class);
        this.calendarService = services.getRequiredService(CalendarService.class);
        this.pluginConfiguration = services.getRequiredService(PluginConfiguration.class);
    }

    /**
     * Sends the player a chat message with the standard plugin prefix.
     */
    protected void message(Player player, String text) {
        Messages.send(player, text);
    }

    protected boolean opCommand(Player player, String[] args) {
        if (args[0].equalsIgnoreCase("edit")) {
            if (args.length == 1) {
                scheduler.runTask(() -> this.editor.startEditing(player));
            } else {
                try {
                    int day = Integer.parseInt(args[1]);
                    if (day < 1 || day > 24) {
                        throw new NumberFormatException("not a day from the calendar");
                    }
                    switch (args[2].toLowerCase()) {
                        case "addcmd":
                            this.editor.addCommand(day,
                                    String.join(" ", Arrays.asList(args).subList(3, args.length)));
                            break;
                        case "clearcmds":
                            this.editor.clearCommands(day);
                            break;
                        case "additem":
                            this.editor.addItem(day, player.getInventory().getItemInMainHand());
                            break;
                        case "clearitems":
                            this.editor.clearItems(day);
                            break;
                        case "addlocation":
                            handleAddLocation(player, day);
                            break;
                        case "clearlocations":
                            this.editor.clearDoorInventoryHolder(day);
                            break;
                        case "test":
                            try {
                                this.rewards.get(day).orElseThrow().reward(
                                        player,
                                        pluginConfiguration.getFullInventoryAction());
                            } catch (RewardInventoryException exception) {
                                Messages.sendException(player, exception);
                            }
                            break;
                        default:
                            throw new NumberFormatException("wrong usage");
                    }
                } catch (ArrayIndexOutOfBoundsException | NumberFormatException exception) {
                    this.message(player, "Error: " + exception.getMessage());
                    this.message(player, "use \"edit [day] (addcmd/clearcmds/additem/clearitems/addlocation/clearlocations/test ([command]))\"");
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    /**
     * Handles {@code edit <day> addlocation} — validates that the player
     * targets a container block, checks for duplicate registration, and
     * registers the location.
     */
    private void handleAddLocation(Player player, int day) {
        Block target = player.getTargetBlockExact(15);
        if (target == null) {
            this.message(player, "Error: please target a valid storage container");
            return;
        }
        BlockState state = target.getState();
        if (!(state instanceof Container)) {
            this.message(player, "Error: please target a valid storage container");
            return;
        }
        Location location = target.getLocation();
        BlockLocation blockLocation = BlockLocation.fromLocation(location);
        if (this.locations.hasAssociation(blockLocation)) {
            DoorReward existing = this.locations.getDoor(blockLocation);
            this.message(player,
                    "Error: this storage container is already linked to calendar door "
                            + existing.getDay());
            return;
        }
        // Check if this container is already linked to another door
        this.editor.addDoorInventoryHolder(day, location);
        this.message(player, "Added storage container at x=" + location.getBlockX()
                + ", y=" + location.getBlockY() + ", z=" + location.getBlockZ()
                + " to calendar door " + day);
    }

    /**
     * Re-reads calendar.cfg and re-applies the door rewards so admins do
     * not have to restart the server after editing the file.
     */
    private void reloadCalendarSettings() {
        try {
            pluginConfiguration.load(this.services);
        } catch (IOException | org.bukkit.configuration.InvalidConfigurationException exception) {
            logger.log(Level.WARNING,
                    "IO error while reloading calendar configuration: "
                            + exception.getLocalizedMessage());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (sender instanceof Player player && !player.isOp()) {
                this.message(player, "This command is only available to operators.");
                return true;
            }
            reloadCalendarSettings();
            return true;
        }
        if (sender instanceof Player player) {
            if (args.length > 0 && args[0].equalsIgnoreCase("last")) {
                Optional<CalendarState> optState = this.calendarRepository.getCalendar(player);
                if (optState.isEmpty()) {
                    this.message(player, Messages.MSG_WRONG_TIME);
                    return true;
                }
                if (!Messages.notifyAboutUnopenedDoors(
                        player,
                        optState.get(),
                        this.dateChecker.getDayOfMonth())) {
                    this.message(player, Messages.MSG_NO_UNOPENED_DOORS);
                }
                return true;
            }
            if (args.length > 0 && player.isOp()) {
                if (this.opCommand(player, args)) {
                    return true;
                }
            }

            openCalendar(player);
            return true;
        } else {
            sender.sendMessage("not supported");
        }
        return false;
    }

    void openCalendar(Player player) {
        if (!pluginConfiguration.isInventoryViewEnabled()) {
            return;
        }
        try {
            CalendarState state = this.calendarService.openCalendar(player);
            scheduler.runTask(() -> new InventoryCalendarView(
                    state,
                    this.dateChecker.getDayOfMonth()).show());
        } catch (XcraftAdventException exception) {
            Messages.sendException(player, exception);
        }
    }
}
