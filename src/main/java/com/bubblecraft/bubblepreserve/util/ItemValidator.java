package com.bubblecraft.bubblepreserve.util;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class ItemValidator {

    private final List<String> allowedItemTypes;
    private final List<String> blockedItemTypes;

    public ItemValidator(boolean requireCustomModelData, List<String> allowedItemTypes, List<String> blockedItemTypes) {
        this.allowedItemTypes = allowedItemTypes;
        this.blockedItemTypes = blockedItemTypes;
    }

    /**
     * Validate if an item can be stored in the vault
     */
    public ValidationResult validateItem(ItemStack item) {
        if (item == null || item.getAmount() == 0) {
            return new ValidationResult(false, "Item is null or empty");
        }

        // REQUIRED: Item must have custom model data
        @SuppressWarnings("deprecation")
        boolean hasCustomData = item.hasItemMeta() && item.getItemMeta() != null && item.getItemMeta().hasCustomModelData();
        
        if (!hasCustomData) {
            return new ValidationResult(false, "Item must have custom model data to be stored in vault");
        }

        String itemType = item.getType().name();

        // Check if item type is blocked
        if (blockedItemTypes.contains(itemType)) {
            return new ValidationResult(false, "Item type '" + itemType + "' is blocked");
        }

        // Check if item type is allowed (if list is not empty)
        if (!allowedItemTypes.isEmpty() && !allowedItemTypes.contains(itemType)) {
            return new ValidationResult(false, "Item type '" + itemType + "' is not allowed");
        }

        return new ValidationResult(true, "Item is valid");
    }

    /**
     * Get item name for display
     */
    public String getItemDisplayName(ItemStack item) {
        if (item == null) return "Unknown";

        ItemMeta meta = item.getItemMeta();
        if (meta != null && meta.hasDisplayName()) {
            @SuppressWarnings("deprecation")
            String displayName = meta.getDisplayName();
            return displayName;
        }

        return item.getType().name();
    }

    /**
     * Get custom model data
     */
    public int getCustomModelData(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        
        ItemMeta meta = item.getItemMeta();
        @SuppressWarnings("deprecation")
        boolean hasCmd = meta != null && meta.hasCustomModelData();
        
        if (hasCmd) {
            @SuppressWarnings("deprecation")
            int cmd = meta.getCustomModelData();
            return cmd;
        }

        return 0;
    }

    public static class ValidationResult {
        private final boolean valid;
        private final String message;

        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }
    }
}
