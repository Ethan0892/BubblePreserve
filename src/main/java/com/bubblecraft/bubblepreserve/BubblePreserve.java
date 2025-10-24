package com.bubblecraft.bubblepreserve;

import com.bubblecraft.bubblepreserve.command.VaultCommandExecutor;
import com.bubblecraft.bubblepreserve.command.VaultTabCompleter;
import com.bubblecraft.bubblepreserve.database.DatabaseManager;
import com.bubblecraft.bubblepreserve.listener.VaultListener;
import com.bubblecraft.bubblepreserve.util.ConfigManager;
import com.bubblecraft.bubblepreserve.util.ItemValidator;
import com.bubblecraft.bubblepreserve.vault.VaultManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;

public class BubblePreserve extends JavaPlugin {

    private DatabaseManager databaseManager;
    private VaultManager vaultManager;
    private ItemValidator itemValidator;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        // Save default config
        saveDefaultConfig();

        // Initialize config manager
        configManager = new ConfigManager(this, getLogger());
        
        if (configManager.debugMode) {
            getLogger().info("Debug mode enabled!");
        }

        // Initialize database
        try {
            databaseManager = new DatabaseManager(
                    configManager.dbType,
                    configManager.dbConfig,
                    getLogger(),
                    this
            );
            getLogger().info("Database initialized successfully!");
        } catch (SQLException e) {
            getLogger().severe("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
            disablePlugin();
            return;
        }

        // Initialize item validator
        itemValidator = new ItemValidator(
                configManager.requireCustomModelData,
                configManager.allowedItemTypes,
                configManager.blockedItemTypes
        );

        // Initialize vault manager
        vaultManager = new VaultManager(databaseManager, configManager, itemValidator, getLogger());

        // Register commands
        registerCommands();

        // Register event listeners
        registerListeners();

        // Schedule auto-save task
        if (configManager.autoSaveEnabled) {
            scheduleAutoSave();
        }

        getLogger().info("BubblePreserve has been enabled!");
        getLogger().info("Database type: " + configManager.dbType);
        getLogger().info("Default vault size: " + configManager.defaultVaultSize + " slots");
    }

    @Override
    public void onDisable() {
        if (vaultManager != null) {
            vaultManager.shutdown();
        }

        if (databaseManager != null) {
            databaseManager.shutdown();
        }

        getLogger().info("BubblePreserve has been disabled!");
    }

    private void registerCommands() {
        VaultCommandExecutor vaultCommandExecutor = new VaultCommandExecutor(
                vaultManager,
                itemValidator,
                configManager
        );

        VaultTabCompleter vaultTabCompleter = new VaultTabCompleter();

        getCommand("vaultskin").setExecutor(vaultCommandExecutor);
        getCommand("vaultskin").setTabCompleter(vaultTabCompleter);

        getLogger().info("Commands registered successfully!");
    }

    private void registerListeners() {
        VaultListener vaultListener = new VaultListener(
                vaultManager,
                itemValidator,
                configManager
        );

        getServer().getPluginManager().registerEvents(vaultListener, this);

        getLogger().info("Event listeners registered successfully!");
    }

    private void scheduleAutoSave() {
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (configManager.debugMode) {
                getLogger().info("Auto-saving vault data...");
            }
            // Auto-save is handled through vault manager sessions
        }, configManager.autoSaveInterval * 20L, configManager.autoSaveInterval * 20L);

        getLogger().info("Auto-save task scheduled every " + configManager.autoSaveInterval + " seconds");
    }

    private void disablePlugin() {
        getServer().getPluginManager().disablePlugin(this);
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public VaultManager getVaultManager() {
        return vaultManager;
    }

    public ItemValidator getItemValidator() {
        return itemValidator;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
