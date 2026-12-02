package de.groovybyte.spigot.xcraftadvent.entity;

import de.groovybyte.spigot.xcraftadvent.exception.opening.RewardInventoryException;
import de.groovybyte.spigot.xcraftadvent.utils.ItemUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import de.groovybyte.spigot.xcraftadvent.PluginConfiguration.FullInventoryAction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Immutable configured reward for one calendar door.
 */
public record DoorReward(int day, List<ItemStack> rewardItems,
                         List<String> rewardCommands) {

    public DoorReward {
        rewardItems = List.copyOf(rewardItems);
        rewardCommands = List.copyOf(rewardCommands);
    }

    /**
     * Creates a door reward from a configuration section.
     *
     * @param day           calendar day
     * @param configuration calendar configuration
     * @return a newly created immutable reward
     */
    public static DoorReward load(int day, ConfigurationSection configuration) {
        List<ItemStack> items = new ArrayList<>();
        int itemNumber = 1;
        String path = "rewards.door" + day + ".item" + itemNumber;
        while (configuration.contains(path)) {
            @Nullable ItemStack item = configuration.getItemStack(path);
            if (!ItemUtils.isEmpty(item)) {
                items.add(Objects.requireNonNull(item));
            }
            itemNumber++;
            path = "rewards.door" + day + ".item" + itemNumber;
        }
        List<String> commands = configuration
                .getStringList("rewards.door" + day + ".commands");
        return new DoorReward(day, items, commands);
    }

    public int getDay() {
        return day;
    }

    public boolean hasItems() {
        return !rewardItems.isEmpty();
    }

    public ItemStack[] getItems() {
        return rewardItems.toArray(ItemStack[]::new);
    }

    public boolean hasCommands() {
        return !rewardCommands.isEmpty();
    }

    public String[] getCommands() {
        return rewardCommands.toArray(String[]::new);
    }

    public boolean isEmpty() {
        return !hasItems() && !hasCommands();
    }

    /**
     * Validates and grants this reward to a player.
     *
     * @param player reward recipient
     * @throws RewardInventoryException if item rewards cannot fit
     */
    public void reward(Player player, FullInventoryAction fullInventoryAction)
            throws RewardInventoryException {
        ItemStack[] copies = ItemUtils.copyItems(rewardItems);
        if (hasItems()) {
            Inventory simulation = Bukkit.createInventory(null, player.getInventory().getSize());
            simulation.setContents(player.getInventory().getContents());
            if (!simulation.addItem(copies).isEmpty()) {
                if (fullInventoryAction == FullInventoryAction.FAIL_OPENING) {
                    throw new RewardInventoryException(day, fullInventoryAction);
                }
            }
        }
        for (String command : rewardCommands) {
            command = command.replace("@p", player.getName());
            player.getServer().dispatchCommand(
                    player.getServer().getConsoleSender(), command);
        }
        if (hasItems()) {
            Collection<ItemStack> overflow = player.getInventory()
                    .addItem(copies)
                    .values();
            if (!overflow.isEmpty()) {
                if (fullInventoryAction == FullInventoryAction.DROP_ITEMS) {
                    World world = Objects.requireNonNull(player.getWorld());
                    Location location = Objects.requireNonNull(player.getLocation());
                    overflow.forEach(item -> world.dropItemNaturally(location, item));
                }
            }
        }
    }
}
