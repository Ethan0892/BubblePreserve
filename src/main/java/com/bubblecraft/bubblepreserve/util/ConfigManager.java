package com.bubblecraft.bubblepreserve.util;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.logging.Logger;

public class ConfigManager {

    private final JavaPlugin plugin;
    private final Logger logger;
    private FileConfiguration config;

    // Database settings
    public String dbType;
    public Map<String, Object> dbConfig;

    // Vault settings
    public int defaultVaultSize;
    public int maxVaultSize;
    public int minVaultSize;
    public boolean expandable;
    public int expansionCostPerSlot;

    // Validation settings
    public boolean requireCustomModelData;
    public List<String> allowedItemTypes;
    public List<String> blockedItemTypes;

    // Display settings
    public String vaultGUITitle;
    public boolean showCustomNames;
    public boolean showItemCount;
    public String openEffect;

    // Notification settings
    public boolean notificationsEnabled;
    public boolean broadcastAdminActions;
    public String prefix;
    public Map<String, String> messages;

    // Advanced settings
    public boolean autoSaveEnabled;
    public int autoSaveInterval;
    public int maxStackSize;
    public boolean compressNBT;
    public boolean allowOfflineAccess;

    // Debug settings
    public boolean debugMode;
    public boolean checkUpdates;

    public ConfigManager(JavaPlugin plugin, Logger logger) {
        this.plugin = plugin;
        this.logger = logger;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();

        try {
            loadDatabaseSettings();
            loadVaultSettings();
            loadValidationSettings();
            loadDisplaySettings();
            loadNotificationSettings();
            loadAdvancedSettings();
            loadDebugSettings();
            logger.info("Configuration loaded successfully");
        } catch (Exception e) {
            logger.severe("Error loading configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadDatabaseSettings() {
        dbType = config.getString("database.type", "SQLite");
        
        dbConfig = new HashMap<>();
        dbConfig.put("type", dbType);

        Map<String, Object> sqliteSection = new HashMap<>();
        sqliteSection.put("filename", config.getString("database.sqlite.filename", "bubblepreserve.db"));
        dbConfig.put("sqlite", sqliteSection);

        Map<String, Object> mysqlSection = new HashMap<>();
        mysqlSection.put("host", config.getString("database.mysql.host", "localhost"));
        mysqlSection.put("port", config.getInt("database.mysql.port", 3306));
        mysqlSection.put("database", config.getString("database.mysql.database", "bubblepreserve"));
        mysqlSection.put("username", config.getString("database.mysql.username", "root"));
        mysqlSection.put("password", config.getString("database.mysql.password", "password"));
        mysqlSection.put("max-pool-size", config.getInt("database.mysql.max-pool-size", 10));
        mysqlSection.put("min-idle", config.getInt("database.mysql.min-idle", 5));
        mysqlSection.put("connection-timeout", config.getLong("database.mysql.connection-timeout", 30000L));
        mysqlSection.put("idle-timeout", config.getLong("database.mysql.idle-timeout", 600000L));
        mysqlSection.put("max-lifetime", config.getLong("database.mysql.max-lifetime", 1800000L));
        dbConfig.put("mysql", mysqlSection);
    }

    private void loadVaultSettings() {
        defaultVaultSize = config.getInt("vault.default-size", 27);
        maxVaultSize = config.getInt("vault.max-size", 54);
        minVaultSize = config.getInt("vault.min-size", 9);
        expandable = config.getBoolean("vault.expandable", true);
        expansionCostPerSlot = config.getInt("vault.expansion-cost-per-slot", 100);

        // Validate sizes
        if (defaultVaultSize < minVaultSize) defaultVaultSize = minVaultSize;
        if (defaultVaultSize > maxVaultSize) defaultVaultSize = maxVaultSize;
    }

    private void loadValidationSettings() {
        requireCustomModelData = config.getBoolean("validation.require-custom-model-data", true);
        allowedItemTypes = new ArrayList<>(config.getStringList("validation.allowed-item-types"));
        blockedItemTypes = new ArrayList<>(config.getStringList("validation.blocked-item-types"));
    }

    private void loadDisplaySettings() {
        vaultGUITitle = colorize(config.getString("display.vault-gui-title", "&6&lItem Skin Vault"));
        showCustomNames = config.getBoolean("display.show-custom-names", true);
        showItemCount = config.getBoolean("display.show-item-count", true);
        openEffect = config.getString("display.open-effect", "ENCHANT");
    }

    private void loadNotificationSettings() {
        notificationsEnabled = config.getBoolean("notifications.enabled", true);
        broadcastAdminActions = config.getBoolean("notifications.broadcast-admin-actions", false);
        prefix = colorize(config.getString("notifications.prefix", "&6[&bBubblePreserve&6] &r"));

        messages = new HashMap<>();
        if (config.contains("notifications.messages")) {
            for (String key : config.getConfigurationSection("notifications.messages").getKeys(false)) {
                messages.put(key, colorize(config.getString("notifications.messages." + key, "")));
            }
        }
    }

    private void loadAdvancedSettings() {
        autoSaveEnabled = config.getBoolean("advanced.auto-save-enabled", true);
        autoSaveInterval = config.getInt("advanced.auto-save-interval", 300);
        maxStackSize = config.getInt("advanced.max-stack-size", 64);
        compressNBT = config.getBoolean("advanced.compress-nbt", true);
        allowOfflineAccess = config.getBoolean("advanced.allow-offline-access", true);
    }

    private void loadDebugSettings() {
        debugMode = config.getBoolean("plugin.debug", false);
        checkUpdates = config.getBoolean("plugin.check-updates", true);
    }

    /**
     * Colorize string with & color codes
     */
    public static String colorize(String text) {
        if (text == null) return null;
        return text.replace('&', '§');
    }

    /**
     * Get a message from config with placeholders replaced
     */
    public String getMessage(String key, Map<String, String> placeholders) {
        String message = messages.getOrDefault(key, "");
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        return message;
    }

    /**
     * Get a message from config
     */
    public String getMessage(String key) {
        return getMessage(key, null);
    }

    /**
     * Format message with prefix
     */
    public String formatMessage(String message) {
        return prefix + message;
    }
}
