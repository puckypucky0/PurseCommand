package me.puckypucky.commands;

import me.puckypucky.config.ConfigManager;
import me.puckypucky.util.BalanceUtil;
import me.puckypucky.util.MiniMessageUtil;
import me.puckypucky.util.PlayerUtil;
import me.puckypucky.util.ParseUtil;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class PurseCommand implements CommandExecutor, TabCompleter {

    private final ConfigManager config;

    private final String withdrawSub;
    private final String depositSub;
    private final String balanceSub;
    private final String reloadSub;

    private final String withdrawPermission;
    private final String depositPermission;
    private final String balancePermission;
    private final String reloadPermission;

    public PurseCommand(ConfigManager config) {
        this.config = config;

        withdrawSub = config.getSubcommand("withdraw");
        depositSub = config.getSubcommand("deposit");
        balanceSub = config.getSubcommand("balance");
        reloadSub = config.getSubcommand("reload");

        withdrawPermission = config.getPermission("withdraw");
        depositPermission = config.getPermission("deposit");
        balancePermission = config.getPermission("balance");
        reloadPermission = config.getPermission("reload");

    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.getMessagePrefixed("console-not-allowed"));
            return true;
        }

        if (args.length == 0) {
            sendError(player, config.getPlaceholderMessage("no-subcommand", withdrawSub, depositSub, balanceSub, reloadSub));
            return true;
        }
        String sub = args[0].toLowerCase();

        // /purse <withdraw>
        if (sub.equals(withdrawSub)) {
            if (player.hasPermission(withdrawPermission))
                handleWithdraw(player, args);

            else sendPermissionError(player);
        }
        // /purse <deposit>
        else if (sub.equals(depositSub)) {
            if (player.hasPermission(depositPermission))
                handleDeposit(player, args);

            else sendPermissionError(player);
        }
        // /purse <balance>
        else if (sub.equals(balanceSub)) {
            if (player.hasPermission(balancePermission))
                handleBalance(player);

            else sendPermissionError(player);
        }
        // /purse <reload>
        else if (sub.equals(reloadSub)) {
            if (player.hasPermission(reloadPermission))
                handleReload(player);

            else sendPermissionError(player);
        }

        else
            sendError(player, config.getPlaceholderMessage("unknown-subcommand", withdrawSub, depositSub, balanceSub, reloadSub));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        if (commandSender instanceof Player player) {
            List<String> suggestions = new ArrayList<>();
            if (args.length == 1)
                suggestions.addAll(
                        subcommandTabcompleteList(player).stream()
                                .filter(sub -> sub.startsWith(args[0].toLowerCase()))
                                .toList()
                );

            else if (args.length == 2) {
                String sub = args[0].toLowerCase();
                suggestions.addAll(config.getTabcompleteAmountsForPlayer(player, sub));
            }

            return suggestions;
        }
        return List.of();
    }

    private List<String> subcommandTabcompleteList(Player player) {
        boolean withdraw = config.getTabcompleteStatus("withdraw");
        boolean deposit = config.getTabcompleteStatus("deposit");
        boolean balance = config.getTabcompleteStatus("balance");
        boolean reload = config.getTabcompleteStatus("reload");
        List<String> list = new ArrayList<>();

        if (withdraw) {
            if (player.hasPermission(withdrawPermission))
                list.add(withdrawSub);
        }
        if (deposit) {
            if (player.hasPermission(depositPermission))
                list.add(depositSub);
        }
        if (balance) {
            if (player.hasPermission(balancePermission))
                list.add(balanceSub);
        }
        if (reload) {
            if (player.hasPermission(reloadPermission))
                list.add(reloadSub);
        }

        return list;
    }

    private void handleWithdraw(Player player, String[] args) {
        if (!isValidAmount(args)) {
            sendError(player, config.getMessagePrefixed("withdraw-invalid-amount"));
            return;
        }

        int amount = ParseUtil.safeIntParse(args[1]);

        // Max withdraw amount check
        if (amount > config.getMaxWithdrawAmount()) {
            String message = config.getPlaceholderMessage("withdraw-too-much",config.getMaxWithdrawAmount() + " gold");

            if (BalanceUtil.checkForBankrupt(player, amount))
                message += config.getMessage("withdraw-too-much-bankrupt");

            sendError(player, message);
            return;
        }

        // Bankrupt check
        if (BalanceUtil.checkForBankrupt(player, amount)) {
            sendError(player, config.getMessagePrefixed("withdraw-bankrupt"));
            return;
        }

        // Full inventory limitation check
        boolean inventoryLimitationCheck = config.getWithdrawalLimitation();
        int leftover = BalanceUtil.handleWithdrawal(player, amount, inventoryLimitationCheck);

        String message = String.format(
                config.getMessagePrefixed("withdraw-success"),
                amount, BalanceUtil.getGold(player)
        );

        if (leftover == -2)
            sendError(player, config.getMessagePrefixed("withdraw-inventory-full"));

        else {
            if (leftover != -1)
                message += String.format(config.getMessage("withdraw-success-leftover"), leftover);

            player.sendMessage(MiniMessageUtil.deserialize(
                    message
            ));
        }
    }

    private void handleDeposit(Player player, String[] args) {
        if (!isValidAmount(args)) {
            sendError(player, config.getMessagePrefixed("deposit-invalid-amount"));
            return;
        }

        int depositAmount = ParseUtil.safeIntParse(args[1]);
        int goldAmount = PlayerUtil.itemCountInInventory(player, Material.GOLD_INGOT);
        int maxDepositAmount = config.getMaxDepositAmount();

        if (goldAmount < depositAmount) {
            sendError(player, String.format(
                    config.getMessagePrefixed(goldAmount == 0 ? "deposit-zero" : "deposit-not-enough"), goldAmount)
            );
        } else if (depositAmount > maxDepositAmount) {
            sendError(
                    player, config.getPlaceholderMessage("deposit-too-much", maxDepositAmount)
            );
        } else {
            BalanceUtil.handleDeposit(player, depositAmount);
            player.sendMessage(MiniMessageUtil.deserialize(
                    config.getPlaceholderMessage("deposit-success",  depositAmount, BalanceUtil.getGold(player))
            ));
        }
    }

    private void handleBalance(Player player) {
        long balance = BalanceUtil.getGold(player);

        player.sendMessage(MiniMessageUtil.deserialize(
                config.getPlaceholderMessage("balance", balance)
        ));
    }

    private void handleReload(Player player) {
        player.sendMessage(MiniMessageUtil.deserialize(
                config.reload()
        ));
    }

    private boolean isValidAmount(String[] args) {
        return args.length > 1 && ParseUtil.safeIntParse(args[1]) > 0;
    }

    private void sendError(Player player, String message) {
        player.sendMessage(MiniMessageUtil.deserialize(
                "<red>" + message + "</red>"
        ));
    }

    private void sendPermissionError(Player player) {
        sendError(player, config.getMessagePrefixed("no-permission"));
    }
}