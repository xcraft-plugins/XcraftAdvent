package de.groovybyte.spigot.xcraftadvent.listener;

import de.groovybyte.spigot.xcraftadvent.CalendarEditor;
import de.groovybyte.spigot.xcraftadvent.CalendarService;
import de.groovybyte.spigot.xcraftadvent.IServiceProvider;
import de.groovybyte.spigot.xcraftadvent.Messages;
import de.groovybyte.spigot.xcraftadvent.entity.CalendarState;
import de.groovybyte.spigot.xcraftadvent.exception.XcraftAdventException;
import de.groovybyte.spigot.xcraftadvent.view.InventoryCalendarView;
import org.bukkit.Sound;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

public class InventoryListener implements Listener {

    private final CalendarEditor editor;
    private final JavaPlugin plugin;
    private final CalendarService calendarService;

    public InventoryListener(IServiceProvider services) {
        this.editor = services.getRequiredService(CalendarEditor.class);
        this.plugin = services.getRequiredService(JavaPlugin.class);
        this.calendarService = services.getRequiredService(CalendarService.class);
    }

    public boolean isChestInventory(@Nullable Inventory inventory) {
        return inventory != null && inventory.getType().equals(InventoryType.CHEST);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        HumanEntity clickedBy = event.getWhoClicked();
        if (!(clickedBy instanceof Player player)) {
            return;
        }
        Inventory clickedInventory = event.getClickedInventory();
        if (!isChestInventory(clickedInventory)) {
            return;
        }
        if (player.isOp() && editor.isEditing(player)) {
            editor.edit(event);
            return;
        }

        if (!(event.getInventory().getHolder() instanceof InventoryCalendarView view)) {
            return;
        }
        CalendarState calendar = view.getCalendar();
        if (!calendar.getOwner().getUniqueId().equals(player.getUniqueId())) {
            return;
        }

        event.setCancelled(true);
        Integer day = view.getClickedDay(event);
        if (day != null) {

            // deferred to the next tick: inventories must not be mutated
            // while the click event is still being processed
            this.plugin.getServer().getScheduler().runTask(this.plugin, () -> {
                try {
                    calendarService.openDoor(player, day);
                    view.update();
                    player.playSound(player.getEyeLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1f);
                } catch (XcraftAdventException exception) {
                    Messages.sendException(player, exception);
                }
            });
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        HumanEntity closedBy = event.getPlayer();
        if (!(closedBy instanceof Player player)) {
            return;
        }
        Inventory closedInventory = event.getInventory();
        if (!isChestInventory(closedInventory)) {
            return;
        }
        if (this.editor.isEditing(player)) {
            this.editor.stopEditing();
        }
    }
}
