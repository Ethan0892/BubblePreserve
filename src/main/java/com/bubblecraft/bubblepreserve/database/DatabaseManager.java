package com.bubblecraft.bubblepreserve.database;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.logging.Logger;

public class DatabaseManager {

    private final HikariDataSource dataSource;
    private final String dbType;
    private final Logger logger;
    private final Gson gson;
    private final ExecutorService executorService;
    private final JavaPlugin plugin;

    public DatabaseManager(String type, Map<String, Object> config, Logger logger, JavaPlugin plugin) throws SQLException {
        this.logger = logger;
        this.dbType = type;
        this.gson = new Gson();
        this.executorService = Executors.newFixedThreadPool(4);
        this.plugin = plugin;

        try {
            if (type.equalsIgnoreCase("MySQL")) {
                this.dataSource = setupMySQL(config);
            } else if (type.equalsIgnoreCase("SQLite")) {
                this.dataSource = setupSQLite(config);
            } else {
                throw new IllegalArgumentException("Unknown database type: " + type);
            }
            initializeTables();
            logger.info("Database connection established successfully!");
        } catch (SQLException e) {
            logger.severe("Failed to initialize database: " + e.getMessage());
            throw e;
        }
    }

    private HikariDataSource setupMySQL(Map<String, Object> config) {
        Map<String, Object> mysqlConfig = (Map<String, Object>) config.get("mysql");
        
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(String.format("jdbc:mysql://%s:%s/%s",
                mysqlConfig.get("host"),
                mysqlConfig.get("port"),
                mysqlConfig.get("database")));
        hikariConfig.setUsername((String) mysqlConfig.get("username"));
        hikariConfig.setPassword((String) mysqlConfig.get("password"));
        hikariConfig.setMaximumPoolSize(((Number) mysqlConfig.get("max-pool-size")).intValue());
        hikariConfig.setMinimumIdle(((Number) mysqlConfig.get("min-idle")).intValue());
        hikariConfig.setConnectionTimeout(((Number) mysqlConfig.get("connection-timeout")).longValue());
        hikariConfig.setIdleTimeout(((Number) mysqlConfig.get("idle-timeout")).longValue());
        hikariConfig.setMaxLifetime(((Number) mysqlConfig.get("max-lifetime")).longValue());

        return new HikariDataSource(hikariConfig);
    }

    private HikariDataSource setupSQLite(Map<String, Object> config) {
        @SuppressWarnings("unchecked")
        Map<String, Object> sqliteConfig = (Map<String, Object>) config.get("sqlite");
        
        // Ensure plugin data folder exists
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        
        // Create database file in plugins/BubblePreserve/ directory
        File dbFile = new File(plugin.getDataFolder(), (String) sqliteConfig.get("filename"));
        String dbPath = dbFile.getAbsolutePath();
        
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl("jdbc:sqlite:" + dbPath);
        hikariConfig.setMaximumPoolSize(5);

        return new HikariDataSource(hikariConfig);
    }

    private void initializeTables() throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            // Players table
            conn.createStatement().execute(
                    "CREATE TABLE IF NOT EXISTS players (" +
                            "uuid VARCHAR(36) PRIMARY KEY," +
                            "username VARCHAR(16)," +
                            "vault_size INT DEFAULT 27," +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                            "last_access TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                            ")"
            );

            // Vault items table
            conn.createStatement().execute(
                    "CREATE TABLE IF NOT EXISTS vault_items (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "player_uuid VARCHAR(36) NOT NULL," +
                            "slot INT NOT NULL," +
                            "item_data LONGBLOB NOT NULL," +
                            "item_name VARCHAR(255)," +
                            "custom_model_data INT," +
                            "stored_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                            "FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE," +
                            "UNIQUE (player_uuid, slot)" +
                            ")"
            );

            // Item history table for audit logging
            conn.createStatement().execute(
                    "CREATE TABLE IF NOT EXISTS item_history (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "player_uuid VARCHAR(36) NOT NULL," +
                            "action VARCHAR(50) NOT NULL," +
                            "item_name VARCHAR(255)," +
                            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                            "FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE" +
                            ")"
            );

            logger.info("Database tables initialized successfully!");
        }
    }

    /**
     * Store an item in a player's vault
     */
    public CompletableFuture<Boolean> storeItem(String playerUUID, String playerName, int slot, ItemStack item) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = dataSource.getConnection()) {
                // Ensure player exists
                ensurePlayerExists(conn, playerUUID, playerName);

                // Clean the item before storage (remove lore and enchantments)
                ItemStack cleanedItem = cleanItem(item);

                // Serialize item
                byte[] itemData = serializeItem(cleanedItem);
                String itemName = cleanedItem.hasItemMeta() && cleanedItem.getItemMeta().hasDisplayName() 
                        ? cleanedItem.getItemMeta().getDisplayName() 
                        : cleanedItem.getType().name();
                int customModelData = 0;
                if (cleanedItem.hasItemMeta() && cleanedItem.getItemMeta().hasCustomModelData()) {
                    @SuppressWarnings("deprecation")
                    int cmd = cleanedItem.getItemMeta().getCustomModelData();
                    customModelData = cmd;
                }

                // Store item
                String upsertSQL;
                if (dbType.equalsIgnoreCase("MySQL")) {
                    upsertSQL = "INSERT INTO vault_items (player_uuid, slot, item_data, item_name, custom_model_data) " +
                            "VALUES (?, ?, ?, ?, ?) " +
                            "ON DUPLICATE KEY UPDATE item_data=?, item_name=?, custom_model_data=?";
                } else {
                    upsertSQL = "INSERT OR REPLACE INTO vault_items (player_uuid, slot, item_data, item_name, custom_model_data) " +
                            "VALUES (?, ?, ?, ?, ?)";
                }

                try (PreparedStatement stmt = conn.prepareStatement(upsertSQL)) {
                    stmt.setString(1, playerUUID);
                    stmt.setInt(2, slot);
                    stmt.setBytes(3, itemData);
                    stmt.setString(4, itemName);
                    stmt.setInt(5, customModelData);

                    if (dbType.equalsIgnoreCase("MySQL")) {
                        stmt.setBytes(6, itemData);
                        stmt.setString(7, itemName);
                        stmt.setInt(8, customModelData);
                    }

                    stmt.executeUpdate();
                }

                // Log history
                logAction(conn, playerUUID, "STORE", itemName);
                updateLastAccess(conn, playerUUID);

                logger.info("Stored item '" + itemName + "' in vault for player " + playerName);
                return true;
            } catch (Exception e) {
                logger.severe("Error storing item: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        }, executorService);
    }

    /**
     * Retrieve an item from a player's vault
     */
    public CompletableFuture<ItemStack> retrieveItem(String playerUUID, int slot) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = dataSource.getConnection()) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "SELECT item_data FROM vault_items WHERE player_uuid = ? AND slot = ?")) {
                    stmt.setString(1, playerUUID);
                    stmt.setInt(2, slot);

                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        byte[] itemData = rs.getBytes("item_data");
                        ItemStack item = deserializeItem(itemData);
                        updateLastAccess(conn, playerUUID);
                        return item;
                    }
                }
            } catch (Exception e) {
                logger.severe("Error retrieving item: " + e.getMessage());
                e.printStackTrace();
            }
            return null;
        }, executorService);
    }

    /**
     * Get all items in a player's vault
     */
    public CompletableFuture<Map<Integer, ItemStack>> getVaultItems(String playerUUID) {
        return CompletableFuture.supplyAsync(() -> {
            Map<Integer, ItemStack> items = new HashMap<>();
            try (Connection conn = dataSource.getConnection()) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "SELECT slot, item_data FROM vault_items WHERE player_uuid = ? ORDER BY slot")) {
                    stmt.setString(1, playerUUID);

                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        int slot = rs.getInt("slot");
                        byte[] itemData = rs.getBytes("item_data");
                        ItemStack item = deserializeItem(itemData);
                        items.put(slot, item);
                    }
                    updateLastAccess(conn, playerUUID);
                }
            } catch (Exception e) {
                logger.severe("Error retrieving vault items: " + e.getMessage());
                e.printStackTrace();
            }
            return items;
        }, executorService);
    }

    /**
     * Remove an item from a player's vault
     */
    public CompletableFuture<Boolean> removeItem(String playerUUID, int slot) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = dataSource.getConnection()) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM vault_items WHERE player_uuid = ? AND slot = ?")) {
                    stmt.setString(1, playerUUID);
                    stmt.setInt(2, slot);

                    int affected = stmt.executeUpdate();
                    if (affected > 0) {
                        logAction(conn, playerUUID, "REMOVE", "Item at slot " + slot);
                        updateLastAccess(conn, playerUUID);
                        return true;
                    }
                }
            } catch (Exception e) {
                logger.severe("Error removing item: " + e.getMessage());
                e.printStackTrace();
            }
            return false;
        }, executorService);
    }

    /**
     * Get player's vault size
     */
    public CompletableFuture<Integer> getVaultSize(String playerUUID) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = dataSource.getConnection()) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "SELECT vault_size FROM players WHERE uuid = ?")) {
                    stmt.setString(1, playerUUID);

                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        return rs.getInt("vault_size");
                    }
                }
            } catch (Exception e) {
                logger.severe("Error getting vault size: " + e.getMessage());
            }
            return 27; // Default size
        }, executorService);
    }

    /**
     * Set player's vault size
     */
    public CompletableFuture<Boolean> setVaultSize(String playerUUID, int newSize) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = dataSource.getConnection()) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE players SET vault_size = ? WHERE uuid = ?")) {
                    stmt.setInt(1, newSize);
                    stmt.setString(2, playerUUID);

                    int affected = stmt.executeUpdate();
                    if (affected > 0) {
                        logAction(conn, playerUUID, "VAULT_EXPANDED", "Size: " + newSize);
                        return true;
                    }
                }
            } catch (Exception e) {
                logger.severe("Error setting vault size: " + e.getMessage());
            }
            return false;
        }, executorService);
    }

    /**
     * Get used slots count
     */
    public CompletableFuture<Integer> getUsedSlots(String playerUUID) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = dataSource.getConnection()) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "SELECT COUNT(*) as count FROM vault_items WHERE player_uuid = ?")) {
                    stmt.setString(1, playerUUID);

                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        return rs.getInt("count");
                    }
                }
            } catch (Exception e) {
                logger.severe("Error getting used slots: " + e.getMessage());
            }
            return 0;
        }, executorService);
    }

    /**
     * Clear all items from a player's vault
     */
    public CompletableFuture<Boolean> clearVault(String playerUUID) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = dataSource.getConnection()) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM vault_items WHERE player_uuid = ?")) {
                    stmt.setString(1, playerUUID);

                    int affected = stmt.executeUpdate();
                    if (affected > 0) {
                        logAction(conn, playerUUID, "VAULT_CLEARED", "Cleared " + affected + " items");
                    }
                    return true;
                }
            } catch (Exception e) {
                logger.severe("Error clearing vault: " + e.getMessage());
            }
            return false;
        }, executorService);
    }

    // Helper methods

    /**
     * Clean an item by removing lore and enchantments
     */
    private ItemStack cleanItem(ItemStack item) {
        ItemStack cleaned = item.clone();
        
        if (cleaned.hasItemMeta()) {
            ItemMeta meta = cleaned.getItemMeta();
            if (meta != null) {
                // Remove lore
                List<String> emptyLore = new ArrayList<>();
                meta.setLore(emptyLore);
                
                // Remove enchantments
                for (org.bukkit.enchantments.Enchantment enchantment : meta.getEnchants().keySet()) {
                    meta.removeEnchant(enchantment);
                }
                
                cleaned.setItemMeta(meta);
            }
        }
        
        return cleaned;
    }

    private void ensurePlayerExists(Connection conn, String uuid, String username) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT OR IGNORE INTO players (uuid, username) VALUES (?, ?)")) {
            stmt.setString(1, uuid);
            stmt.setString(2, username);
            stmt.executeUpdate();
        }
    }

    private void updateLastAccess(Connection conn, String playerUUID) {
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE players SET last_access = CURRENT_TIMESTAMP WHERE uuid = ?")) {
            stmt.setString(1, playerUUID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.warning("Could not update last access: " + e.getMessage());
        }
    }

    private void logAction(Connection conn, String playerUUID, String action, String details) {
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO item_history (player_uuid, action, item_name) VALUES (?, ?, ?)")) {
            stmt.setString(1, playerUUID);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.warning("Could not log action: " + e.getMessage());
        }
    }

    private byte[] serializeItem(ItemStack item) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
        dataOutput.writeObject(item);
        dataOutput.close();
        return outputStream.toByteArray();
    }

    private ItemStack deserializeItem(byte[] data) throws IOException, ClassNotFoundException {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
        BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);
        ItemStack item = (ItemStack) dataInput.readObject();
        dataInput.close();
        return item;
    }

    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }

        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Database connection closed");
        }
    }
}
