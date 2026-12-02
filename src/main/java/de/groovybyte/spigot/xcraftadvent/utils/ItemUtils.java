package de.groovybyte.spigot.xcraftadvent.utils;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;
import java.util.List;

public class ItemUtils {
    /**
     * @return true when the item is null, air, or has no amount
     */
    public static boolean isEmpty(@Nullable ItemStack item) {
        return item == null
                || item.getType() == Material.AIR
                || item.getAmount() <= 0;
    }

    /**
     * Creates independent clones of an array of item stacks.
     *
     * @param items items to clone
     * @return cloned array
     */
    public static ItemStack[] copyItems(ItemStack[] items) {
        ItemStack[] copies = new ItemStack[items.length];
        for (int index = 0; index < items.length; index++) {
            copies[index] = items[index] == null ? new ItemStack(Material.AIR) : items[index].clone();
        }
        return copies;
    }

    /**
     * @return an independent clone, or null
     */
    public static @Nullable ItemStack copy(@Nullable ItemStack item) {
        return item == null ? null : item.clone();
    }

    public static ItemStack[] copyItems(List<ItemStack> items) {
        ItemStack[] copies = new ItemStack[items.size()];
        for (int index = 0; index < items.size(); index++) {
            copies[index] = items.get(index).clone();
        }
        return copies;
    }
}
