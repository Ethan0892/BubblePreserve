package com.bubblecraft.bubblepreserve.command;

import com.bubblecraft.bubblepreserve.util.ConfigManager;
import com.bubblecraft.bubblepreserve.util.ItemValidator;
import com.bubblecraft.bubblepreserve.vault.VaultManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class VaultCommandExecutor implements CommandExecutor {

    private final VaultManager vaultManager;
    private final ItemValidator itemValidator;
    private final ConfigManager config;

    public VaultCommandExecutor(VaultManager vaultManager, ItemValidator itemValidator, ConfigManager config) {
        this.vaultManager = vaultManager;
        this.itemValidator = itemValidator;
        this.config = config;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command can only be executed by players!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("bubblepreserve.vault.use")) {
            player.sendMessage(config.formatMessage("§cYou don't have permission to use this command!"));
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "open":
                handleOpen(player);
                break;
            case "add":
                handleAdd(player);
                break;
            case "remove":
                handleRemove(player, args);
                break;
            case "list":
                handleList(player);
                break;
            case "info":
                handleInfo(player);
                break;
            case "help":
                sendHelp(player);
                break;
            default:
                player.sendMessage(config.formatMessage("§cUnknown command. Type /vaultskin help for help."));
        }

        return true;
    }

    private void handleOpen(Player player) {
        if (!player.hasPermission("bubblepreserve.vault.use")) {
            player.sendMessage(config.formatMessage("§cYou don't have permission to do this!"));
            return;
        }

        vaultManager.openVault(player);
    }

    private void handleAdd(Player player) {
        if (!player.hasPermission("bubblepreserve.vault.use")) {
            player.sendMessage(config.formatMessage("§cYou don't have permission to do this!"));
            return;
        }

        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (itemInHand == null || itemInHand.getAmount() == 0) {
            player.sendMessage(config.formatMessage("§cYou must hold an item to store!"));
            return;
        }

        // Validate item
        ItemValidator.ValidationResult validation = itemValidator.validateItem(itemInHand);
        if (!validation.isValid()) {
            player.sendMessage(config.formatMessage("§c" + validation.getMessage()));
            return;
        }

        // Add to vault
        vaultManager.addItemToVault(player, itemInHand);
        player.getInventory().setItemInMainHand(null);
    }

    private void handleRemove(Player player, String[] args) {
        if (!player.hasPermission("bubblepreserve.vault.use")) {
            player.sendMessage(config.formatMessage("§cYou don't have permission to do this!"));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(config.formatMessage("§cUsage: /vaultskin remove <slot>"));
            return;
        }

        try {
            int slot = Integer.parseInt(args[1]) - 1;

            if (slot < 0) {
                player.sendMessage(config.formatMessage("§cSlot must be positive!"));
                return;
            }

            vaultManager.removeItemFromVault(player, slot);
        } catch (NumberFormatException e) {
            player.sendMessage(config.formatMessage("§cSlot must be a number!"));
        }
    }

    private void handleList(Player player) {
        if (!player.hasPermission("bubblepreserve.vault.use")) {
            player.sendMessage(config.formatMessage("§cYou don't have permission to do this!"));
            return;
        }

        player.sendMessage(config.formatMessage("§aVault contents:"));
        player.sendMessage("§7Open your vault to view items: §b/vaultskin open");
    }

    private void handleInfo(Player player) {
        if (!player.hasPermission("bubblepreserve.vault.use")) {
            player.sendMessage(config.formatMessage("§cYou don't have permission to do this!"));
            return;
        }

        player.sendMessage(config.formatMessage("§6=== Vault Information ==="));
    }

    private void sendHelp(Player player) {
        player.sendMessage(config.formatMessage("§6=== BubblePreserve Help ==="));
        player.sendMessage("§b/vaultskin open §7- Open your vault");
        player.sendMessage("§b/vaultskin add §7- Store item in hand to vault");
        player.sendMessage("§b/vaultskin remove <slot> §7- Remove item from vault");
        player.sendMessage("§b/vaultskin list §7- List vault contents");
        player.sendMessage("§b/vaultskin info §7- View vault information");
        player.sendMessage("§b/vaultskin help §7- Show this help message");
    }
}
