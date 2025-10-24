package com.bubblecraft.bubblepreserve.vault;

import com.bubblecraft.bubblepreserve.database.DatabaseManager;
import com.bubblecraft.bubblepreserve.util.ConfigManager;
import com.bubblecraft.bubblepreserve.util.ItemValidator;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.logging.Logger;

public class VaultManager {

    private final DatabaseManager db;
    private final ConfigManager config;
    private final ItemValidator itemValidator;
    private final Logger logger;

    private final Map<UUID, VaultSession> activeSessions = new HashMap<>();

    public VaultManager(DatabaseManager db, ConfigManager config, ItemValidator itemValidator, Logger logger) {
        this.db = db;
        this.config = config;
        this.itemValidator = itemValidator;
        this.logger = logger;
    }

    /**
     * Open a player's vault
     */
    public void openVault(Player player) {
        UUID playerUUID = player.getUniqueId();
        String playerUUIDString = playerUUID.toString();

        // Get vault size and items
        db.getVaultSize(playerUUIDString).thenAccept(size -> {
            Bukkit.getScheduler().runTask(Bukkit.getPluginManager().getPlugin("BubblePreserve"), () -> {
                // Create vault inventory
                Inventory vaultInventory = Bukkit.createInventory(null, size, config.vaultGUITitle);

                // Fetch items
                db.getVaultItems(playerUUIDString).thenAccept(items -> {
                    Bukkit.getScheduler().runTask(Bukkit.getPluginManager().getPlugin("BubblePreserve"), () -> {
                        // Add items to inventory
                        for (Map.Entry<Integer, ItemStack> entry : items.entrySet()) {
                            vaultInventory.setItem(entry.getKey(), entry.getValue());
                        }

                        // Open inventory
                        player.openInventory(vaultInventory);

                        // Create and store session
                        VaultSession session = new VaultSession(playerUUID, player.getName(), vaultInventory, size);
                        activeSessions.put(playerUUID, session);

                        if (config.notificationsEnabled) {
                            player.sendMessage(config.formatMessage(config.getMessage("vault-opened")));
                        }

                        // Play effect
                        if (!config.openEffect.equals("NONE")) {
                            try {
                                player.getWorld().spawnParticle(
                                        org.bukkit.Particle.valueOf(config.openEffect),
                                        player.getLocation(),
                                        10
                                );
                            } catch (IllegalArgumentException e) {
                                logger.warning("Invalid particle effect: " + config.openEffect);
                            }
                        }
                    });
                }).exceptionally(e -> {
                    logger.severe("Failed to fetch vault items: " + e.getMessage());
                    return null;
                });
            });
        }).exceptionally(e -> {
            logger.severe("Failed to get vault size: " + e.getMessage());
            return null;
        });
    }

    /**
     * Close a player's vault and save changes
     */
    public void closeVault(Player player) {
        UUID playerUUID = player.getUniqueId();
        VaultSession session = activeSessions.remove(playerUUID);

        if (session != null) {
            saveVaultInventory(player, playerUUID, session.getInventory(), session.getSize());
        }
    }

    /**
     * Save vault inventory to database
     */
    private void saveVaultInventory(Player player, UUID playerUUID, Inventory inventory, int maxSize) {
        List<ItemStack> rejectedItems = new ArrayList<>();
        
        for (int slot = 0; slot < maxSize; slot++) {
            ItemStack item = inventory.getItem(slot);

            if (item != null && item.getType() != Material.AIR) {
                // Validate item before saving
                ItemValidator.ValidationResult validation = itemValidator.validateItem(item);
                if (!validation.isValid()) {
                    logger.warning("Invalid item rejected from vault: " + validation.getMessage());
                    // Collect rejected items to return to player
                    rejectedItems.add(item.clone());
                    db.removeItem(playerUUID.toString(), slot);
                    continue;
                }
                
                // Item is valid, save it
                db.storeItem(playerUUID.toString(), "", slot, item);
            } else {
                // Slot is empty, remove it from database
                db.removeItem(playerUUID.toString(), slot);
            }
        }
        
        // Return rejected items to player's inventory
        if (!rejectedItems.isEmpty()) {
            for (ItemStack rejectedItem : rejectedItems) {
                // Try to add to player inventory
                if (player.getInventory().firstEmpty() != -1) {
                    player.getInventory().addItem(rejectedItem);
                } else {
                    // If inventory is full, drop item at player's location
                    player.getWorld().dropItem(player.getLocation(), rejectedItem);
                }
            }
            
            if (config.notificationsEnabled) {
                player.sendMessage(config.formatMessage("§c" + rejectedItems.size() + " item(s) removed from vault - they must have custom model data!"));
            }
        }
    }

    /**
     * Add item to player's vault
     */
    public void addItemToVault(Player player, ItemStack item) {
        UUID playerUUID = player.getUniqueId();
        String playerUUIDString = playerUUID.toString();

        db.getUsedSlots(playerUUIDString).thenAccept(usedSlots -> {
            db.getVaultSize(playerUUIDString).thenAccept(maxSize -> {
                Bukkit.getScheduler().runTask(Bukkit.getPluginManager().getPlugin("BubblePreserve"), () -> {
                    if (usedSlots >= maxSize) {
                        if (config.notificationsEnabled) {
                            player.sendMessage(config.formatMessage(config.getMessage("vault-full")));
                        }
                        return;
                    }

                    // Find first empty slot
                    db.getVaultItems(playerUUIDString).thenAccept(items -> {
                        for (int slot = 0; slot < maxSize; slot++) {
                            if (!items.containsKey(slot)) {
                                // Found empty slot
                                db.storeItem(playerUUIDString, player.getName(), slot, item);
                                if (config.notificationsEnabled) {
                                    String itemName = item.hasItemMeta() && item.getItemMeta().hasDisplayName()
                                            ? "Item"
                                            : item.getType().name();
                                    Map<String, String> placeholders = new HashMap<>();
                                    placeholders.put("item_name", itemName);
                                    player.sendMessage(config.formatMessage(config.getMessage("item-stored", placeholders)));
                                }
                                return;
                            }
                        }
                    });
                });
            });
        });
    }

    /**
     * Remove item from player's vault
     */
    public void removeItemFromVault(Player player, int slot) {
        UUID playerUUID = player.getUniqueId();

        db.removeItem(playerUUID.toString(), slot).thenAccept(success -> {
            if (success && config.notificationsEnabled) {
                Bukkit.getScheduler().runTask(Bukkit.getPluginManager().getPlugin("BubblePreserve"), () -> {
                    player.sendMessage(config.formatMessage(config.getMessage("item-retrieved")));
                });
            }
        });
    }

    /**
     * Get active session for player
     */
    public VaultSession getSession(Player player) {
        return activeSessions.get(player.getUniqueId());
    }

    /**
     * Check if player has active vault session
     */
    public boolean hasActiveSession(Player player) {
        return activeSessions.containsKey(player.getUniqueId());
    }

    /**
     * Clear all sessions on shutdown
     */
    public void shutdown() {
        activeSessions.clear();
    }

    /**
     * Inner class for managing active vault sessions
     */
    public static class VaultSession {
        private final UUID playerUUID;
        private final String playerName;
        private final Inventory inventory;
        private final int size;
        private final long openTime;

        public VaultSession(UUID playerUUID, String playerName, Inventory inventory, int size) {
            this.playerUUID = playerUUID;
            this.playerName = playerName;
            this.inventory = inventory;
            this.size = size;
            this.openTime = System.currentTimeMillis();
        }

        public UUID getPlayerUUID() {
            return playerUUID;
        }

        public String getPlayerName() {
            return playerName;
        }

        public Inventory getInventory() {
            return inventory;
        }

        public int getSize() {
            return size;
        }

        public long getOpenTime() {
            return openTime;
        }

        public long getSessionDuration() {
            return System.currentTimeMillis() - openTime;
        }
    }
}
