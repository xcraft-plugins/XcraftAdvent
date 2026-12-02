package de.groovybyte.spigot.xcraftadvent;

import de.groovybyte.spigot.xcraftadvent.entity.DoorReward;
import de.groovybyte.spigot.xcraftadvent.service.CalendarLocationService;
import de.groovybyte.spigot.xcraftadvent.utils.ItemUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.Nullable;
import java.util.Objects;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class CalendarEditor {

    public final static String META_KEY = "CalendarEditing";
    //p.setMetadata("calendarEditing", new FixedMetadataValue(this.plugin, true));

    protected final XcraftAdvent plugin;
    protected final CalendarRewards rewards;
    protected final CalendarLocationService locations;
    protected final PluginConfiguration pluginConfiguration;
    protected final java.util.logging.Logger logger;
    protected @Nullable Player player = null;
    protected final Inventory inventory;
    protected int editingDay;

    public CalendarEditor(IServiceProvider services) {
        this.plugin = (XcraftAdvent) services.getRequiredService(JavaPlugin.class);
        this.rewards = services.getRequiredService(CalendarRewards.class);
        this.locations = services.getRequiredService(CalendarLocationService.class);
        this.pluginConfiguration = services.getRequiredService(PluginConfiguration.class);
        this.logger = services.getRequiredService(java.util.logging.Logger.class);
        this.inventory = plugin.getServer().createInventory(null, InventoryType.CHEST, Messages.INV_FILL);
    }

    protected DoorReward getDoor(int day) {
        return this.rewards.get(day).orElseThrow(
                () -> new IllegalArgumentException("Not a calendar door: " + day));
    }

    protected boolean inSelectionInv() {
        return editingDay == 0;
    }

    protected void setSelectionInv() {
        ItemStack[] content = new ItemStack[24];
        ItemStack item;
        ItemMeta meta;
        DoorReward door;
        for (int day = 1; day <= 24; day++) {
            door = this.getDoor(day);

            item = new ItemStack(door.isEmpty() ? Material.COBWEB : Material.CHEST, 1);
            meta = Objects.requireNonNull(item.getItemMeta());

            List<String> lore = new ArrayList<>();
            if (door.isEmpty()) {
                lore.add("leer");
            } else {
                if (door.hasItems()) {
                    lore.add("enthält: " + Arrays
                            .stream(door.getItems())
                            .limit(5)
                            .map((ItemStack itemStack) -> itemStack.getType().toString())
                            .collect(Collectors.joining(", ")));
                }
                if (door.hasCommands()) {
                    lore.add("führt " + door.getCommands().length + " Commands aus");
                }
            }
            meta.setDisplayName(String.format(Messages.ITEM_EDIT_DAY, day));
            meta.setLore(lore);

            item.setItemMeta(meta);
            content[day - 1] = item;
        }
        this.inventory.setContents(content);
        this.editingDay = 0;
    }

    protected void setDayInv(int day) {
        DoorReward door = this.getDoor(day);
        this.inventory.setContents(door.getItems());
        this.editingDay = day;
    }

    public void clearCommands(int day) {
        pluginConfiguration.getConfiguration().set("rewards.door" + day + ".commands", null);
        this.rewards.load(pluginConfiguration.getConfiguration());
        try {
            this.pluginConfiguration.save();
        } catch (IOException exception) {
            this.logger.log(Level.WARNING, "config io error");
        }
    }

    public void addCommand(int day, String command) {
        command = command.trim();
        if (command.isEmpty()) {
            return;
        }
        List<String> commands = pluginConfiguration.getConfiguration().getStringList("rewards.door" + day + ".commands");
        commands.add(command);
        pluginConfiguration.getConfiguration().set("rewards.door" + day + ".commands", commands);
        this.rewards.load(pluginConfiguration.getConfiguration());
        try {
            this.pluginConfiguration.save();
        } catch (IOException exception) {
            this.logger.log(Level.WARNING, "config io error");
        }
    }

    /**
     * Adds an item to a door's rewards. The item is appended to the existing
     * list (item1, item2, ...).
     */
    public void addItem(int day, ItemStack item) {
        if (ItemUtils.isEmpty(item)) {
            return;
        }
        int itemNumber = 1;
        String path = "rewards.door" + day + ".item" + itemNumber;
        while (pluginConfiguration.getConfiguration().contains(path)) {
            itemNumber++;
            path = "rewards.door" + day + ".item" + itemNumber;
        }
        pluginConfiguration.getConfiguration().set(path, item);
        this.rewards.load(pluginConfiguration.getConfiguration());
        try {
            this.pluginConfiguration.save();
        } catch (IOException exception) {
            this.logger.log(Level.WARNING, "config io error");
        }
    }

    /**
     * Removes all items from a door's rewards.
     */
    public void clearItems(int day) {
        int itemNumber = 1;
        String path = "rewards.door" + day + ".item" + itemNumber;
        while (pluginConfiguration.getConfiguration().contains(path)) {
            pluginConfiguration.getConfiguration().set(path, null);
            itemNumber++;
            path = "rewards.door" + day + ".item" + itemNumber;
        }
        this.rewards.load(pluginConfiguration.getConfiguration());
        try {
            this.pluginConfiguration.save();
        } catch (IOException exception) {
            this.logger.log(Level.WARNING, "config io error");
        }
    }

    public void startEditing(Player player) {
        if (this.player != null) {
            player.sendMessage("editing in progress");
            return;
        }
        this.player = player;
        this.setSelectionInv();
        this.player.openInventory(this.inventory);
    }

    public void edit(InventoryClickEvent event) {
        if (this.inSelectionInv()) {
            event.setCancelled(true);
            this.setDayInv(event.getRawSlot() + 1);
        } else {

        }
    }

    public boolean isEditing(Player player) {
        return this.player != null && this.player.equals(player);
    }

    public void stopEditing() {
        if (!this.inSelectionInv()) {
            int MAX_INVENTORY_SLOTS = 54;
            List<ItemStack> items = Arrays.stream(this.inventory.getContents())
                    .filter(itemStack -> !ItemUtils.isEmpty(itemStack))
                    .map(ItemUtils::copy)
                    .limit(MAX_INVENTORY_SLOTS)
                    .toList();
            for (int itemNumber = 1; itemNumber <= MAX_INVENTORY_SLOTS; itemNumber++) {
                String path = "rewards.door" + this.editingDay
                        + ".item" + itemNumber;
                pluginConfiguration.getConfiguration().set(path, null);
            }
            for (int index = 0; index < items.size(); index++) {
                pluginConfiguration.getConfiguration().set(
                        "rewards.door" + this.editingDay + ".item" + (index + 1),
                        items.get(index));
            }
            this.rewards.load(pluginConfiguration.getConfiguration());

            try {
                this.pluginConfiguration.save();
            } catch (IOException exception) {
                this.logger.log(Level.WARNING, "config io error");
            }
        }
        this.player = null;
    }

    /**
     * Adds a physical chest location for a door day.
     * The location is stored in config under {@code rewards.doorN.locations}
     * and registered in {@link CalendarLocationService}.
     */
    public void addDoorInventoryHolder(int day, Location location) {
        String key = "rewards.door" + day + ".locations";
        @SuppressWarnings("unchecked")
        List<Location> locations = (List<Location>) pluginConfiguration.getConfiguration().getList(key);
        if (locations == null) {
            locations = new ArrayList<>();
        }
        locations.add(location);
        pluginConfiguration.getConfiguration().set(key, locations);
        this.locations.associate(location, day);
        try {
            pluginConfiguration.save();
        } catch (IOException exception) {
            this.logger.log(Level.WARNING, "config io error");
        }
    }

    /**
     * Removes all physical chest locations for a door day.
     * Clears the config key and removes matching entries from
     * {@link CalendarLocationService}.
     */
    public void clearDoorInventoryHolder(int day) {
        String key = "rewards.door" + day + ".locations";
        pluginConfiguration.getConfiguration().set(key, null);
        this.locations.clear(day);
        try {
            pluginConfiguration.save();
        } catch (IOException exception) {
            this.logger.log(Level.WARNING, "config io error");
        }
    }
}
