package com.bubblecraft.bubblepreserve.command;

import org.bukkit.entity.Player;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.*;

public class VaultTabCompleter implements TabCompleter {

    private static final List<String> MAIN_COMMANDS = Arrays.asList(
            "open",
            "add",
            "remove",
            "list",
            "info",
            "help"
    );

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        // Only for players
        if (!(sender instanceof Player)) {
            return new ArrayList<>();
        }

        Player player = (Player) sender;

        // Permission check
        if (!player.hasPermission("bubblepreserve.vault.use")) {
            return new ArrayList<>();
        }

        // No arguments - show main commands
        if (args.length == 0) {
            return MAIN_COMMANDS;
        }

        // First argument - filter commands
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            List<String> completions = new ArrayList<>();

            for (String command_name : MAIN_COMMANDS) {
                if (command_name.startsWith(input)) {
                    completions.add(command_name);
                }
            }

            return completions;
        }

        // Second argument - context-sensitive completion
        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            String input = args[1].toLowerCase();

            // Remove command - show slot numbers (1-27)
            if (subCommand.equals("remove")) {
                List<String> slots = new ArrayList<>();
                for (int i = 1; i <= 27; i++) {
                    String slot = String.valueOf(i);
                    if (slot.startsWith(input)) {
                        slots.add(slot);
                    }
                }
                return slots;
            }
        }

        return new ArrayList<>();
    }
}
