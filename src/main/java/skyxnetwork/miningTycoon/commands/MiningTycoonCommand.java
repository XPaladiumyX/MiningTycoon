package skyxnetwork.miningTycoon.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.managers.ItemManager;
import skyxnetwork.miningTycoon.managers.ValidationService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MiningTycoonCommand implements CommandExecutor {

    private final MiningTycoon plugin;
    private final MiningTycoonWipeCommand wipeCommand;

    public MiningTycoonCommand(MiningTycoon plugin, MiningTycoonWipeCommand wipeCommand) {
        this.plugin = plugin;
        this.wipeCommand = wipeCommand;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "top":
                return handleTop(sender, args);

            case "placeholders":
                return handlePlaceholders(sender);

            case "reload":
            case "save":
            case "version":
            case "enchant":
            case "wipe":
            case "form":
            case "bedrock":
            case "validate":
            case "help":
                if (!sender.hasPermission("miningtycoon.admin")) {
                    sender.sendMessage("§cYou don't have permission to use this command!");
                    return true;
                }
                break;
            default:
                sendHelp(sender);
                return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload":
                sender.sendMessage("§7[§6MiningTycoon§7] §eReloading plugin...");

                // Reload config
                plugin.reloadConfig();

                // Reload zone requirements
                plugin.getZoneManager().reload();

                // Reload mines (blocks)
                plugin.getMineManager().reload();

                // Reload all items
                plugin.getItemManager().loadAllItems();

                // Reload prestige portals and rebirth configs
                plugin.getPrestigePortalManager().reload();
                plugin.getPrestigeManager().reload();

                // Reload area gates
                plugin.getAreaGateManager().reload();

                // Reload community generator
                plugin.getCommunityGeneratorConfig().reload();
                plugin.getFastTPManager().reload();
                plugin.getAfkManager().reload();
                plugin.getWorldGuardManager().invalidateCache();
                plugin.getLeaderboardService().reload();
                plugin.getBedrockSupport().reloadShopCatalog();
                plugin.getMineMasteryManager().reload();
                plugin.getDailyContractManager().reload();
                plugin.getPetLevelManager().reload();
                plugin.getArmorSetBonusManager().reload();
                plugin.getPickaxeSpecializationManager().reload();

                // Save all player data
                plugin.getDataStorage().saveAllData();

                sender.sendMessage("§7[§6MiningTycoon§7] §aPlugin reloaded successfully!");
                sender.sendMessage("§7[§6MiningTycoon§7] §aLoaded " +
                        plugin.getZoneManager().getZoneCount() + " zones");
                sender.sendMessage("§7[§6MiningTycoon§7] §aLoaded " +
                        plugin.getMineManager().getTotalBlockCount() + " mine blocks");
                sender.sendMessage("§7[§6MiningTycoon§7] §aLoaded " +
                        plugin.getItemManager().getAllPickaxeIds().size() + " pickaxes, " +
                        plugin.getItemManager().getAllArmorIds().size() + " armor pieces, and " +
                        plugin.getItemManager().getAllPetIds().size() + " pets");
                sender.sendMessage("§7[§6MiningTycoon§7] §aLoaded " +
                        plugin.getPrestigePortalManager().getPortals().size() + " prestige portal(s)");
                break;

            case "save":
                sender.sendMessage("§7[§6MiningTycoon§7] §eSaving all data...");
                plugin.getDataStorage().saveAllData();
                sender.sendMessage("§7[§6MiningTycoon§7] §aAll data saved successfully!");
                break;

            case "version":
                sender.sendMessage("§7[§6MiningTycoon§7] §eVersion: §a" + plugin.getDescription().getVersion());
                sender.sendMessage("§7[§6MiningTycoon§7] §eAuthor: §aXPaladiumyX");
                sender.sendMessage("§7[§6MiningTycoon§7] §eAPI: §a" + plugin.getDescription().getAPIVersion());
                break;

            case "form":
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cOnly players can open the Bedrock form.");
                    break;
                }
                if (!plugin.getBedrockSupport().isBedrock(player)) {
                    sender.sendMessage("§cYou are not connected through Floodgate.");
                    break;
                }
                if (!plugin.getBedrockSupport().openMainMenu(player)) {
                    sender.sendMessage("§cThe Bedrock form could not be opened. Check the console for details.");
                }
                break;

            case "bedrock":
                sender.sendMessage("§7[§6MiningTycoon§7] §eFloodgate: §a"
                        + (plugin.getServer().getPluginManager().getPlugin("floodgate") != null));
                if (sender instanceof Player player) {
                    sender.sendMessage("§7[§6MiningTycoon§7] §eThis player is Bedrock: §a"
                            + plugin.getBedrockSupport().isBedrock(player));
                }
                break;

            case "validate": {
                ValidationService.Report report = plugin.getValidationService().validate();
                sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                sender.sendMessage("§6§lMiningTycoon Validation");
                if (report.isValid() && report.warnings().isEmpty()) {
                    sender.sendMessage("§a✔ No errors or warnings.");
                } else {
                    sender.sendMessage("§cErrors: §f" + report.errors().size()
                            + " §8| §eWarnings: §f" + report.warnings().size());
                    int shown = 0;
                    for (String error : report.errors()) {
                        if (shown++ >= 20) {
                            sender.sendMessage("§8... " + (report.errors().size() - 20) + " more error(s) in console");
                            break;
                        }
                        sender.sendMessage("§c✖ " + error);
                    }
                    shown = 0;
                    for (String warning : report.warnings()) {
                        if (shown++ >= 20) {
                            sender.sendMessage("§8... " + (report.warnings().size() - 20) + " more warning(s) in console");
                            break;
                        }
                        sender.sendMessage("§e⚠ " + warning);
                    }
                }
                sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                break;
            }

            case "enchant":
                return handleEnchant(sender, args);

            case "wipe":
                return wipeCommand.execute(sender, Arrays.copyOfRange(args, 1, args.length));

            case "help":
            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private boolean handleTop(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /miningtycoon top <level|prestige|afk|rebirth|money|balance|zentium|zentium_balance>");
            return true;
        }
        if (plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") == null) {
            sender.sendMessage("§cPlaceholderAPI is required for leaderboard commands.");
            return true;
        }
        String type = args[1].toLowerCase();
        String title;
        List<String> lines = new ArrayList<>();

        switch (type) {
            case "level":
                title = "§6§lTop 10 Levels";
                for (int i = 1; i <= 10; i++) {
                    String ph = "%miningtycoon_level_top_" + i + "%";
                    String result = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(null, ph);
                    lines.add(result);
                }
                break;
            case "prestige":
                title = "§d§lTop 10 Prestige";
                for (int i = 1; i <= 10; i++) {
                    String ph = "%miningtycoon_prestige_top_" + i + "%";
                    String result = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(null, ph);
                    lines.add(result);
                }
                break;
            case "rebirth":
                title = "§5§lTop 10 Rebirth Points";
                for (int i = 1; i <= 10; i++) {
                    lines.add(me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(null,
                            "%miningtycoon_rebirth_top_" + i + "%"));
                }
                break;
            case "afk":
                title = "§e§lTop 10 AFK Time";
                for (int i = 1; i <= 10; i++) {
                    String ph = "%miningtycoon_afk_top_" + i + "%";
                    String result = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(null, ph);
                    lines.add(result);
                }
                break;
            case "money":
                title = "§6§lTop 10 Mining Wealth (Earned)";
                for (int i = 1; i <= 10; i++) {
                    lines.add(me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(null, "%miningtycoon_money_top_" + i + "%"));
                }
                break;
            case "balance":
                title = "§6§lTop 10 Balance (Current)";
                for (int i = 1; i <= 10; i++) {
                    lines.add(me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(null, "%miningtycoon_balance_top_" + i + "%"));
                }
                break;
            case "zentium":
                title = "§b§lTop 10 Zentium (Earned)";
                for (int i = 1; i <= 10; i++) {
                    lines.add(me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(null, "%miningtycoon_zentium_top_" + i + "%"));
                }
                break;
            case "zentium_balance":
                title = "§b§lTop 10 Zentium Balance (Current)";
                for (int i = 1; i <= 10; i++) {
                    lines.add(me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(null, "%miningtycoon_zentium_balance_top_" + i + "%"));
                }
                break;
            default:
                sender.sendMessage("§cInvalid type! Use: level, prestige, afk, rebirth, money, balance, zentium, zentium_balance");
                return true;
        }

        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━");
        sender.sendMessage(title);
        for (String line : lines) {
            sender.sendMessage(line);
        }
        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━");
        return true;
    }

    private boolean handlePlaceholders(CommandSender sender) {
        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        sender.sendMessage("§6§lMiningTycoon Placeholders");
        sender.sendMessage("");
        String[] placeholders = {
            "%miningtycoon_level_current%",
            "%miningtycoon_level_display%",
            "%miningtycoon_exp_current%",
            "%miningtycoon_exp_needed%",
            "%miningtycoon_exp_display%",
            "%miningtycoon_exp_progress%",
            "%miningtycoon_exp_percent%",
            "%miningtycoon_prestige_current%",
            "%miningtycoon_prestige_display%",
            "%miningtycoon_rebirth_points%",
            "%miningtycoon_exp_multiplier%",
            "%miningtycoon_level_rank%",
            "%miningtycoon_prestige_rank%",
            "%miningtycoon_afk_time%",
            "%miningtycoon_afk_time_detailed%",
            "%miningtycoon_afk_time_seconds%",
            "%miningtycoon_afk_rank%",
            "%miningtycoon_afk_status%",
            "%miningtycoon_afk_top_1% → _10%",
            "%miningtycoon_level_top_1% → _10%",
            "%miningtycoon_prestige_top_1% → _10%",
            "%miningtycoon_rebirth_top_1% → _10%"
        };
        for (String ph : placeholders) {
            sender.sendMessage("§e" + ph);
        }
        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        sender.sendMessage("§6§lMiningTycoon §7- Admin Commands");
        sender.sendMessage("");
        sender.sendMessage("§e/miningtycoon reload §7- Reload the plugin");
        sender.sendMessage("§e/miningtycoon save §7- Save all data");
        sender.sendMessage("§e/miningtycoon version §7- Show version info");
        sender.sendMessage("§e/miningtycoon form §7- Open the native Bedrock form");
        sender.sendMessage("§e/miningtycoon bedrock §7- Show Bedrock detection status");
        sender.sendMessage("§e/miningtycoon validate §7- Check items, shops, mines and portals");
        sender.sendMessage("§e/miningtycoon enchant §7<add|remove> <enchant> <level> <player>");
        sender.sendMessage("§e/miningtycoon wipe §7<player> <flags...> §7- Reset player stats");
        sender.sendMessage("§e/miningtycoon top §7<level|prestige|afk|rebirth> §7- View top 10");
        sender.sendMessage("§e/miningtycoon placeholders §7- List all placeholders");
        sender.sendMessage("§e/miningtycoon help §7- Show this help");
        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private boolean handleEnchant(CommandSender sender, String[] args) {
        String action = args[1].toLowerCase();
        
        if (action.equals("add")) {
            if (args.length < 5) {
                sender.sendMessage(ChatColor.RED + "Usage: /miningtycoon enchant add <enchant> <level> <player>");
                sender.sendMessage(ChatColor.GRAY + "Example: /miningtycoon enchant add tempo 3 Notch");
                return true;
            }
        } else if (action.equals("remove")) {
            if (args.length < 4) {
                sender.sendMessage(ChatColor.RED + "Usage: /miningtycoon enchant remove <enchant> <player>");
                sender.sendMessage(ChatColor.GRAY + "Example: /miningtycoon enchant remove tempo Notch");
                return true;
            }
        } else {
            sender.sendMessage(ChatColor.RED + "Usage: /miningtycoon enchant <add|remove> ...");
            return true;
        }

        String enchantName = args[2].toLowerCase();
        int level;
        Player target;

        if (action.equals("add")) {
            try {
                level = Integer.parseInt(args[3]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Invalid level: " + args[3]);
                return true;
            }

            target = plugin.getServer().getPlayer(args[4]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Player '" + args[4] + "' not found.");
                return true;
            }
        } else {
            level = 0;
            target = plugin.getServer().getPlayer(args[3]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Player '" + args[3] + "' not found.");
                return true;
            }
        }

        ItemStack item = target.getInventory().getItemInMainHand();
        if (item == null || item.getType().isAir()) {
            sender.sendMessage(ChatColor.RED + "Player must be holding an item.");
            return true;
        }

        ItemManager manager = plugin.getItemManager();

        switch (enchantName) {
            case "tempo":
                if (action.equals("add")) {
                    if (level < 1 || level > 5) {
                        sender.sendMessage(ChatColor.RED + "Tempo level must be 1-5.");
                        return true;
                    }
                    if (manager.getPickaxeCooldownReductionLevel(item) > 0) {
                        sender.sendMessage(ChatColor.RED + "This item already has Tempo enchant. Use /mt enchant remove tempo first.");
                        return true;
                    }
                    manager.applyTempoEnchant(item, level);
                    String[] roman = {"", "I", "II", "III", "IV", "V"};
                    target.sendMessage(ChatColor.GREEN + "Applied Tempo " + roman[level] + "!");
                    sender.sendMessage(ChatColor.GREEN + "Applied Tempo " + roman[level] + " to " + target.getName());
                } else {
                    if (manager.getPickaxeCooldownReductionLevel(item) == 0) {
                        sender.sendMessage(ChatColor.RED + "This item doesn't have Tempo enchant.");
                        return true;
                    }
                    manager.removeTempoEnchant(item);
                    target.sendMessage(ChatColor.GREEN + "Tempo enchant removed!");
                    sender.sendMessage(ChatColor.GREEN + "Removed Tempo enchant from " + target.getName());
                }
                break;
            case "veinminer":
                if (action.equals("add")) {
                    if (level < 1 || level > 6) {
                        sender.sendMessage(ChatColor.RED + "VeinMiner level must be 1-6.");
                        return true;
                    }
                    if (manager.getPickaxeVeinMinerLevelFromItem(item) > 0) {
                        sender.sendMessage(ChatColor.RED + "This item already has VeinMiner enchant. Use /mt enchant remove veinminer first.");
                        return true;
                    }
                    manager.applyVeinMinerEnchant(item, level);
                    String[] roman = {"", "I", "II", "III", "IV", "V", "VI"};
                    target.sendMessage(ChatColor.GREEN + "Applied VeinMiner " + roman[level] + "!");
                    sender.sendMessage(ChatColor.GREEN + "Applied VeinMiner " + roman[level] + " to " + target.getName());
                } else {
                    if (manager.getPickaxeVeinMinerLevelFromItem(item) == 0) {
                        sender.sendMessage(ChatColor.RED + "This item doesn't have VeinMiner enchant.");
                        return true;
                    }
                    manager.removeVeinMinerEnchant(item);
                    target.sendMessage(ChatColor.GREEN + "VeinMiner enchant removed!");
                    sender.sendMessage(ChatColor.GREEN + "Removed VeinMiner enchant from " + target.getName());
                }
                break;
            case "godpick":
                if (action.equals("add")) {
                    if (manager.hasGodPickEnchant(item)) {
                        sender.sendMessage(ChatColor.RED + "This item already has GodPick enchant. Use /mt enchant remove godpick first.");
                        return true;
                    }
                    manager.applyGodPickEnchant(item);
                    target.sendMessage(ChatColor.GREEN + "Applied GodPick!");
                    sender.sendMessage(ChatColor.GREEN + "Applied GodPick to " + target.getName());
                } else {
                    if (!manager.hasGodPickEnchant(item)) {
                        sender.sendMessage(ChatColor.RED + "This item doesn't have GodPick enchant.");
                        return true;
                    }
                    manager.removeGodPickEnchant(item);
                    target.sendMessage(ChatColor.GREEN + "GodPick enchant removed!");
                    sender.sendMessage(ChatColor.GREEN + "Removed GodPick enchant from " + target.getName());
                }
                break;
            default:
                sender.sendMessage(ChatColor.RED + "Unknown enchant: " + enchantName);
                break;
        }
        return true;
    }
}