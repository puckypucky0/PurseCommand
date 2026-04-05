package me.puckypucky.config;

import me.puckypucky.util.PlayerUtil;
import me.puckypucky.util.StringUtil;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {

    private final Plugin plugin;
    private FileConfiguration config;

    private String prefix;

    public ConfigManager(Plugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        this.config = plugin.getConfig();
        this.prefix = config.getString("messages.prefix", "");
    }

    public String reload() {
        List<String> errors = new ArrayList<>();

        plugin.reloadConfig();
        this.config = plugin.getConfig();
        this.prefix = config.getString("messages.prefix", "");

        if (getMaxWithdrawAmount() < -1) {
            errors.add(getPlaceholderMessage("reload-error-entry",
                    getMessage("reload-error-max-withdraw-amount")));
            config.set("purse.max-withdraw-amount", 256);
            plugin.saveConfig();
        }

        if (getMaxDepositAmount() < -1) {
            errors.add(getPlaceholderMessage("reload-error-entry",
                    getMessage("reload-error-max-deposit-amount")));
            config.set("purse.max-deposit-amount", 2304);
            plugin.saveConfig();
        }

        if (errors.isEmpty())
            return getMessagePrefixed("reload-success");

        errors.add(0, getPlaceholderMessage("reload-error-message", errors.size()));
        return StringUtil.stringifyList(errors, false);
    }

    /**
     * Returns the maximum withdraw amount.
     */
    public int getMaxWithdrawAmount() {
        return config.getInt("purse.max-withdraw-amount", 256);
    }

    /**
     * Returns the maximum deposit amount.
     * */
    public int getMaxDepositAmount() {
        return config.getInt("purse.max-deposit-amount", 2304);
    }

    /**
     * Returns the withdrawal limitation option.
     * */
    public boolean getWithdrawalLimitation() {
        return config.getBoolean("purse.prevent-withdrawal-when-inventory-full", false);
    }

    /**
     * Returns a raw message string from config with prefix.
     *
     * @param path the message key under messages.*
     * @return the raw message string, empty string if not found
     */
    public String getMessagePrefixed(String path) {
        return prefix + " " + config.getString("messages." + path, "");
    }

    /**
     * Returns a raw message string from config without prefix.
     *
     * @param path the message key under messages.*
     * @return the raw message string, empty string if not found
     */
    public String getMessage(String path) {
        return  config.getString("messages." + path, "");
    }

    /**
     * Returns a raw subcommand string from config.
     *
     * @param path the subcommand key under subcommands.*
     * @return the raw subcommand string, empty string if not found
     */
    public String getSubcommand(String path) {
        return config.getString("subcommands." + path, "");
    }

    /**
     * Returns the required permission for a subcommand
     *
     * @param subcommand the subcommand key under permissions.*
     * @return the permission string, empty "purse.string" if not found
     */
    public String getPermission(String subcommand) {
        return config.getString("permissions." + subcommand, "purse.default");
    }

    /**
     * Returns the specified tab-complete status boolean from config. tab-complete.*.enabled
     *
     * @param subcommand the subcommand to check status.
     *
     */
    public boolean getTabcompleteStatus(String subcommand) {
        return config.getBoolean("tab-complete." + subcommand + ".enabled");
    }

    /**
     * Returns tab-complete amounts for the given subcommand,
     * optionally appending the maximum value if configured.
     *
     * @param subcommand the raw subcommand written by the player
     * @param player;
     * @return sorted list of amount suggestions
     */
    public List<String> getTabcompleteAmountsForPlayer(Player player, String subcommand) {
        List<String> suggestions = new ArrayList<>();

        int maxDepositAmount = getMaxDepositAmount();
        int maxWithdrawAmount = getMaxWithdrawAmount();

        int availableInventorySpace = PlayerUtil.availableInventorySpace(player, Material.GOLD_INGOT);
        int itemCountInInventory = PlayerUtil.itemCountInInventory(player, Material.GOLD_INGOT);

        if (subcommand.equals(getSubcommand("withdraw"))) {
            suggestions.add(
                maxWithdrawAmount < availableInventorySpace
                ? String.valueOf(maxWithdrawAmount)
                : String.valueOf(availableInventorySpace)
            );
        } else if (subcommand.equals(getSubcommand("deposit"))) {
            suggestions.add(
                maxDepositAmount < itemCountInInventory
                ? String.valueOf(maxDepositAmount)
                : String.valueOf(itemCountInInventory)
            );
        }

        if (suggestions.size() == 1 && suggestions.contains("0"))
            return new ArrayList<>();

        return suggestions;
    }

    /**
     * Returns a formatted message with prefix.
     *
     * @param path the message key under messages.*
     * @param args optional format arguments
     * @return the prefixed and formatted message string
     */
    public String getPlaceholderMessage(String path, Object... args) {
        String message = getMessagePrefixed(path);
        return String.format(message, args);
    }
}