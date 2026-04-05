package me.puckypucky.util;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

public class VaultHook {

    private Economy economy;

    /**
     * Attempts to hook into Vault's Economy service.
     *
     * @param plugin the plugin instance used for service registration
     * @return {@code true} if the hook was successful, {@code false} otherwise
     */
    public boolean hook(Plugin plugin) {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null)
            return false;

        RegisteredServiceProvider<Economy> provider = plugin.getServer()
                .getServicesManager()
                .getRegistration(Economy.class);

        if (provider == null)
            return false;

        economy = provider.getProvider();
        return true;
    }

    public double getBalance(Player player) {
        return economy.getBalance(player);
    }

    public boolean has(Player player, double amount) {
        return economy.has(player, amount);
    }

    public void withdraw(Player player, double amount) {
        economy.withdrawPlayer(player, amount);
    }

    public void deposit(Player player, double amount) {
        economy.depositPlayer(player, amount);
    }

    public boolean isHooked() {
        return economy != null;
    }
}