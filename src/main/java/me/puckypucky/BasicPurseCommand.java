package me.puckypucky;

import me.puckypucky.commands.PurseCommand;
import me.puckypucky.config.ConfigManager;
import me.puckypucky.util.VaultHook;
import org.bukkit.plugin.java.JavaPlugin;

public final class BasicPurseCommand extends JavaPlugin {

    private static BasicPurseCommand instance;
    private VaultHook vaultHook;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        instance = this;

        this.vaultHook = new VaultHook();
        if (!vaultHook.hook(this)) {
            getLogger().warning("Vault plugin not found. Please install Vault and restart the server.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.configManager = new ConfigManager(this);

        PurseCommand purseCommand = new PurseCommand(configManager);
        getCommand("purse").setExecutor(purseCommand);
        getCommand("purse").setTabCompleter(purseCommand);

        getLogger().info("BasicPurseCommand enabled.");
    }

    @Override
    public void onDisable() {
        instance = null;
        getLogger().info("BasicPurseCommand disabled.");
    }

    public VaultHook getVaultHook() { return vaultHook; }
    public static BasicPurseCommand getInstance() { return instance; }
}
