package de.groovybyte.spigot.xcraftadvent.view;

import de.groovybyte.spigot.xcraftadvent.Messages;
import de.groovybyte.spigot.xcraftadvent.entity.CalendarState;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.Nullable;
import java.util.Objects;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class InventoryCalendarView implements ICalendarView, InventoryHolder {

    private static final int INVENTORY_SIZE = 54;
    private static final ItemStack SAPLING;
    private static final ItemStack[] FILL;
    private static final ItemStack DOOR_OPEN;
    private static final ItemStack DOOR_CLOSED;
    private static final ItemStack DOOR_24;

    static {
        SAPLING = new ItemStack(Material.SPRUCE_SAPLING, 1);
        ItemMeta meta = Objects.requireNonNull(SAPLING.getItemMeta());
        meta.setDisplayName(" ");
        SAPLING.setItemMeta(meta);

        FILL = new ItemStack[INVENTORY_SIZE];
        for (int index = 0; index < INVENTORY_SIZE; index++) {
            FILL[index] = SAPLING;
        }

        DOOR_OPEN = new ItemStack(Material.CHEST);
        DOOR_CLOSED = new ItemStack(Material.SPRUCE_DOOR);
        DOOR_24 = new ItemStack(Material.DARK_OAK_DOOR);
        meta = Objects.requireNonNull(DOOR_OPEN.getItemMeta());
        meta.setLore(Collections.singletonList(Messages.ITEM_OPENED));
        DOOR_OPEN.setItemMeta(meta);
        meta = Objects.requireNonNull(DOOR_CLOSED.getItemMeta());
        meta.setLore(Collections.singletonList(Messages.ITEM_CLOSED));
        DOOR_CLOSED.setItemMeta(meta);
    }

    private final CalendarState calendar;
    private final Inventory inventory;
    private final Map<Integer, Integer> doors = new HashMap<>();
    private final int currentDay;

    public InventoryCalendarView(CalendarState calendar, int currentDay) {
        this.calendar = calendar;
        this.currentDay = currentDay;
        this.inventory = Bukkit.createInventory(this, INVENTORY_SIZE, Messages.INV_TITLE);
        this.inventory.setMaxStackSize(1);
        update();
    }

    @Override
    public CalendarState getCalendar() {
        return this.calendar;
    }

    @Override
    public Inventory getInventory() {
        return this.inventory;
    }

    @Override
    public void show() {
        update();
        this.calendar.getOwner().openInventory(this.inventory);
    }

    @Override
    public void update() {
        this.doors.clear();
        this.inventory.setStorageContents(FILL.clone());
        for (int day = 1; day <= 24; day++) {
            boolean isOpen = this.calendar.isOpen(day);
            ItemStack door = new ItemStack(isOpen
                    ? DOOR_OPEN
                    : (day == 24) ? DOOR_24 : DOOR_CLOSED);
            ItemMeta meta = Objects.requireNonNull(door.getItemMeta());
            if (isOpen) {
                meta.setLore(Collections.singletonList(Messages.ITEM_OPENED));
            } else if (day > currentDay) {
                int daysUntilOpen = day - currentDay;
                String lore = String.format(day == 24 ? Messages.ITEM_24 : Messages.ITEM_FUTURE,
                        daysUntilOpen,
                        daysUntilOpen == 1 ? "" : "en");
                meta.setLore(Collections.singletonList(lore));
            } else if (day == 24) {
                meta.setLore(Collections.singletonList(Messages.ITEM_24_READY));
            }
            meta.setDisplayName(String.format(Messages.ITEM_NAME, day));
            door.setItemMeta(meta);

            int slot = getDoorPosition(day);
            this.doors.put(slot, day);
            this.inventory.setItem(slot, door);
        }
    }

    /**
     * Resolves a calendar door from the clicked top inventory slot.
     *
     * @param event inventory click event
     * @return the clicked day, or null when the slot is not a door
     */
    public @Nullable Integer getClickedDay(InventoryClickEvent event) {
        if (!Objects.equals(event.getView().getTopInventory(), this.inventory)
                || !Objects.equals(event.getClickedInventory(), this.inventory)) {
            return null;
        }
        return this.doors.get(event.getSlot());
    }

    private static int getDoorPosition(int day) {
        int zeroBasedDay = day - 1;
        return 10 + zeroBasedDay + 2 * (zeroBasedDay / 7) + (zeroBasedDay > 20 ? 2 : 0);
    }

}
