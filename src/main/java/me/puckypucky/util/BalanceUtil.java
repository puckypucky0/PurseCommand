package me.puckypucky.util;

import me.puckypucky.BasicPurseCommand;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;

public class BalanceUtil {

    public static boolean checkForBankrupt(Player player, int amount) {
        VaultHook hook = BasicPurseCommand.getInstance().getVaultHook();

        return hook.getBalance(player) < amount;
    }
    /**
     * Adds gold ingot to player's inventory and handles the deposit process by removing the amount of gold from player's inventory
     * @param player player to add gold ingot.
     * @param amount amount of gold ingot to add.
     * */
    public static void handleDeposit(Player player, int amount) {
        VaultHook hook = BasicPurseCommand.getInstance().getVaultHook();

        player.getInventory().removeItem(new ItemStack(Material.GOLD_INGOT, amount));
        hook.deposit(player, amount);
    }

    /**
     * Withdraws gold from the player's Vault balance and adds ingots to their inventory.
     * Drops any ingots that don't fit on the ground, unless fullInventoryLimitation is enabled.
     *
     * @param player                 the player withdrawing gold
     * @param amount                 the amount of gold to withdraw
     * @param fullInventoryLimitation if true, cancels withdrawal when inventory is full
     * @return leftover amount dropped on the ground, -1 if everything fit, -2 if withdrawal was cancelled due to full inventory
     */
    public static int handleWithdrawal(Player player, int amount, boolean fullInventoryLimitation) {
        VaultHook hook = BasicPurseCommand.getInstance().getVaultHook();
        int availableSpace = PlayerUtil.availableInventorySpace(player, Material.GOLD_INGOT);

        if (fullInventoryLimitation && availableSpace < amount)
            return -2;

        hook.withdraw(player, amount);

        HashMap<Integer, ItemStack> leftover = player.getInventory()
                .addItem(new ItemStack(Material.GOLD_INGOT, amount));

        if (leftover.isEmpty())
            return -1;

        int totalLeftover = leftover.values().stream()
                .mapToInt(ItemStack::getAmount)
                .sum();

        dropItems(player, totalLeftover);

        return totalLeftover;
    }

    /**
     * Drops the specified amount of gold ingots at the player's location in max-stack chunks.
     *
     * @param player the player at whose location items will be dropped
     * @param amount the total amount of gold ingots to drop
     */
    private static void dropItems(Player player, int amount) {
        int remaining = amount;

        while (remaining > 0) {
            int dropAmount = Math.min(remaining, Material.GOLD_INGOT.getMaxStackSize());
            player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.GOLD_INGOT, dropAmount));
            remaining -= dropAmount;
        }
    }

    /**
     * Checks a player's rounded balance.
     * @param player player to check balance
     * @return Balance
     * */
    public static long getGold(Player player) {
        return Math.round(BasicPurseCommand.getInstance().getVaultHook().getBalance(player));
    }
}
