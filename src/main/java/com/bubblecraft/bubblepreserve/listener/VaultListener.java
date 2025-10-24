package com.bubblecraft.bubblepreserve.listener;

import com.bubblecraft.bubblepreserve.util.ConfigManager;
import com.bubblecraft.bubblepreserve.util.ItemValidator;
import com.bubblecraft.bubblepreserve.vault.VaultManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class VaultListener implements Listener {

    private final VaultManager vaultManager;
    private final ItemValidator itemValidator;
    private final ConfigManager config;

    public VaultListener(VaultManager vaultManager, ItemValidator itemValidator, ConfigManager config) {
        this.vaultManager = vaultManager;
        this.itemValidator = itemValidator;
        this.config = config;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        Inventory topInventory = event.getView().getTopInventory();

        // Check if player has an active vault session
        VaultManager.VaultSession session = vaultManager.getSession(player);
        if (session == null) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();
        ItemStack cursorItem = event.getCursor();

        // Only validate items when they're being PLACED INTO the vault (topInventory)
        if (clickedInventory == topInventory) {
            // Shift-click FROM vault (removing) - no validation needed
            if (event.isShiftClick()) {
                return;
            }
            
            // Regular click FROM vault - no validation needed for removal
            return;
        }

        // Items being moved FROM player inventory TO vault - validate them
        if (clickedInventory == player.getInventory()) {
            // Shift-click FROM player inventory (adding to vault)
            if (event.isShiftClick()) {
                if (clickedItem != null && clickedItem.getAmount() > 0) {
                    ItemValidator.ValidationResult validation = itemValidator.validateItem(clickedItem);
                    if (!validation.isValid()) {
                        event.setCancelled(true);
                        if (config.notificationsEnabled) {
                            player.sendMessage(config.formatMessage("§c" + validation.getMessage()));
                        }
                    }
                }
            }
            // Regular click (drag and drop from player inventory to vault)
            else if (cursorItem != null && cursorItem.getAmount() > 0) {
                ItemValidator.ValidationResult validation = itemValidator.validateItem(cursorItem);
                if (!validation.isValid()) {
                    event.setCancelled(true);
                    if (config.notificationsEnabled) {
                        player.sendMessage(config.formatMessage("§c" + validation.getMessage()));
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getPlayer();

        // Check if this is a vault inventory using session
        if (vaultManager.hasActiveSession(player)) {
            vaultManager.closeVault(player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        // Close vault session if player has one
        if (vaultManager.hasActiveSession(player)) {
            vaultManager.closeVault(player);
        }
    }
}
