package de.groovybyte.spigot.xcraftadvent.listener;

import de.groovybyte.spigot.xcraftadvent.CalendarRepository;
import de.groovybyte.spigot.xcraftadvent.CalendarService;
import de.groovybyte.spigot.xcraftadvent.IServiceProvider;
import de.groovybyte.spigot.xcraftadvent.Messages;
import de.groovybyte.spigot.xcraftadvent.datechecker.IDateChecker;
import de.groovybyte.spigot.xcraftadvent.entity.BlockLocation;
import de.groovybyte.spigot.xcraftadvent.entity.DoorReward;
import de.groovybyte.spigot.xcraftadvent.exception.XcraftAdventException;
import de.groovybyte.spigot.xcraftadvent.PluginConfiguration;
import de.groovybyte.spigot.xcraftadvent.service.CalendarLocationService;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;

/**
 * Handles physical door-locations: when a player right-clicks a block
 * registered in {@code rewards.doorN.locations} or opens a chest at
 * such a location, the corresponding calendar door opens.
 */
public class DoorLocationListener implements Listener {

    private final CalendarLocationService locations;
    private final CalendarService calendarService;
    private final CalendarRepository calendarRepository;
    private final IDateChecker dateChecker;
    private final PluginConfiguration pluginConfiguration;

    public DoorLocationListener(IServiceProvider services) {
        this.locations = services.getRequiredService(CalendarLocationService.class);
        this.calendarService = services.getRequiredService(CalendarService.class);
        this.calendarRepository = services.getRequiredService(CalendarRepository.class);
        this.dateChecker = services.getRequiredService(IDateChecker.class);
        this.pluginConfiguration = services.getRequiredService(PluginConfiguration.class);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!pluginConfiguration.isBlockLocationsEnabled()) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) {
            return;
        }

        BlockLocation blockLocation = BlockLocation.fromLocation(clickedBlock.getLocation());
        if (!locations.hasAssociation(blockLocation)) {
            return;
        }
        DoorReward door = locations.getDoor(blockLocation);

        event.setCancelled(true);
        openCalendarDoor(event.getPlayer(), door);
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!pluginConfiguration.isBlockLocationsEnabled()) {
            return;
        }
        HumanEntity playerEntity = event.getPlayer();
        if (!(playerEntity instanceof Player player)) {
            return;
        }

        Inventory inventory = event.getInventory();
        if (inventory.getLocation() == null) {
            return;
        }

        BlockLocation blockLocation = BlockLocation.fromLocation(inventory.getLocation());
        if (!locations.hasAssociation(blockLocation)) {
            return;
        }
        DoorReward door = locations.getDoor(blockLocation);

        event.setCancelled(true);
        openCalendarDoor(player, door);
    }

    /**
     * Opens the calendar door for the given player, checking permissions,
     * active status, and game mode.
     *
     * <p>For physical door-locations the calendar inventory is not open,
     * so the calendar state is updated directly without an inventory view.
     */
    private void openCalendarDoor(Player player, DoorReward door) {
        int day = door.getDay();
        try {
            calendarService.openDoor(player, day);
            player.playSound(player.getEyeLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1f);
        } catch (XcraftAdventException exception) {
            Messages.sendException(player, exception);
        }
    }
}
