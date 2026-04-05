package me.puckypucky.util;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class PlayerUtil {

    /**
     * Returns the specified item count in a player's inventory.
     * @param player player to check inventory
     * @param type item type
     * */
    public static int itemCountInInventory(Player player, Material type) {
        int itemCount = 0;
        for (ItemStack item : player.getInventory().getContents())
            if (item != null && item.getType() == type)
                itemCount += item.getAmount();

        return itemCount;
    }

    /**
     * Return the exact maximum available inventory space for any specific item.
     * @param player player to check inventory
     * @param type item type
     * */
    public static int availableInventorySpace(Player player, Material type) {
        int space = 0;

        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item == null || item.getType().isAir())
                space += type.getMaxStackSize(); // Completely empty

             else if (item.getType() == type)
                space += type.getMaxStackSize() - item.getAmount(); // Half-empty
        }

        return space;
    }

}
