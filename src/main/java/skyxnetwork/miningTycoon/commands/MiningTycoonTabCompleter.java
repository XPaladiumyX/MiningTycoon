package skyxnetwork.miningTycoon.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MiningTycoonTabCompleter implements TabCompleter {

    private final MiningTycoon plugin;

    public MiningTycoonTabCompleter(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        switch (command.getName().toLowerCase()) {
            case "fasttp":
                if (args.length == 1) {
                    completions.addAll(Arrays.asList("zone", "set", "config", "reload"));
                } else if (args.length == 2 && (args[0].equalsIgnoreCase("zone") || args[0].equalsIgnoreCase("set"))) {
                    for (int i = 1; i <= 40; i++) {
                        completions.add(String.valueOf(i));
                    }
                } else if (args.length == 2 && args[0].equalsIgnoreCase("config")) {
                    for (int i = 1; i <= 40; i++) {
                        completions.add(String.valueOf(i));
                    }
                } else if (args.length == 3 && args[0].equalsIgnoreCase("config")) {
                    completions.addAll(Arrays.asList("COAL_ORE", "IRON_ORE", "RAW_IRON_BLOCK", "COPPER_ORE",
                            "RAW_COPPER_BLOCK", "GOLD_ORE", "RAW_GOLD_BLOCK", "LAPIS_ORE", "DIAMOND_ORE",
                            "EMERALD_ORE", "AMETHYST_BLOCK", "DEEPSLATE_COAL_ORE", "DEEPSLATE_IRON_ORE",
                            "DEEPSLATE_COPPER_ORE", "DEEPSLATE_GOLD_ORE", "DEEPSLATE_LAPIS_ORE",
                            "DEEPSLATE_DIAMOND_ORE", "DEEPSLATE_EMERALD_ORE", "NETHER_GOLD_ORE",
                            "NETHER_QUARTZ_ORE", "GILDED_BLACKSTONE", "BLACKSTONE", "GLOWSTONE",
                            "QUARTZ_BLOCK", "ANCIENT_DEBRIS", "CRYING_OBSIDIAN", "END_STONE",
                            "END_STONE_BRICKS", "PURPUR_BLOCK", "CHORUS_PLANT", "OBSIDIAN",
                            "COAL_BLOCK", "IRON_BLOCK", "LODESTONE", "COPPER_BLOCK", "GOLD_BLOCK",
                            "LAPIS_BLOCK", "DIAMOND_BLOCK", "EMERALD_BLOCK", "NETHERITE_BLOCK"));
                }
                break;

            case "afk":
                if (args.length == 1) {
                    completions.addAll(Arrays.asList("playtime", "on", "off"));
                }
                break;

            case "giveitem":
                if (args.length == 1) {
                    completions.addAll(plugin.getItemManager().getAllPickaxeIds());
                } else if (args.length == 2) {
                    return getOnlinePlayerNames();
                }
                break;

            case "givearmor":
                if (args.length == 1) {
                    completions.addAll(plugin.getItemManager().getAllArmorIds());
                } else if (args.length == 2) {
                    return getOnlinePlayerNames();
                }
                break;

            case "givepet":
                if (args.length == 1) {
                    completions.addAll(plugin.getItemManager().getAllPetIds());
                } else if (args.length == 2) {
                    return getOnlinePlayerNames();
                }
                break;

            case "leveladmin":
                if (args.length == 1) {
                    completions.addAll(Arrays.asList("set", "reset"));
                } else if (args.length == 2) {
                    return getOnlinePlayerNames();
                } else if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
                    completions.addAll(Arrays.asList("1", "10", "50", "100", "200", "500"));
                }
                break;

            case "prestigeadmin":
                if (args.length == 1) {
                    completions.addAll(Arrays.asList("set", "reset"));
                } else if (args.length == 2) {
                    return getOnlinePlayerNames();
                } else if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
                    completions.addAll(Arrays.asList("1", "5", "10", "50", "100"));
                }
                break;

            case "multiplieradmin":
                if (args.length == 1) {
                    completions.addAll(Arrays.asList("see", "set", "reset"));
                } else if (args.length == 2) {
                    return getOnlinePlayerNames();
                } else if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
                    completions.addAll(Arrays.asList("10", "25", "50", "75", "100"));
                }
                break;

            case "prestige":
                if (args.length == 1) {
                    completions.addAll(Arrays.asList("confirm", "cancel"));
                }
                break;

            case "permconfig":
                if (args.length == 1) {
                    completions.addAll(Arrays.asList("add", "remove", "check"));
                } else if (args.length == 2) {
                    return getOnlinePlayerNames();
                } else if (args.length == 3) {
                    completions.addAll(Arrays.asList(
                            "miningtycoon.admin",
                            "miningtycoon.prestige.admin",
                            "miningtycoon.level.admin",
                            "miningtycoon.permhandle",
                            "antiblock.bypass"
                    ));
                }
                break;

            case "miningtycoon":
                if (args.length == 1) {
                    completions.addAll(Arrays.asList("reload", "save", "help", "version", "enchant", "wipe", "top",
                            "placeholders", "form", "bedrock", "validate"));
                } else if (args.length == 2 && args[0].equalsIgnoreCase("wipe")) {
                    return getOnlinePlayerNames();
                } else if (args.length >= 3 && args[0].equalsIgnoreCase("wipe")) {
                    completions.addAll(MiningTycoonWipeCommand.flags());
                } else if (args.length == 2 && args[0].equalsIgnoreCase("top")) {
                    completions.addAll(Arrays.asList("level", "prestige", "afk", "rebirth", "money", "balance",
                            "zentium", "zentium_balance"));
                } else if (args.length == 3 && args[0].equalsIgnoreCase("enchant")) {
                    completions.addAll(Arrays.asList("tempo", "veinminer", "godpick"));
                } else if (args.length == 4 && args[0].equalsIgnoreCase("enchant") && args[1].equalsIgnoreCase("add")) {
                    if (args[2].equalsIgnoreCase("veinminer")) {
                        completions.addAll(Arrays.asList("1", "2", "3", "4", "5", "6"));
                    } else if (args[2].equalsIgnoreCase("tempo")) {
                        completions.addAll(Arrays.asList("1", "2", "3", "4", "5"));
                    }
                } else if (args.length == 4 && args[0].equalsIgnoreCase("enchant") && args[1].equalsIgnoreCase("remove")) {
                    return getOnlinePlayerNames();
                } else if (args.length == 5 && args[0].equalsIgnoreCase("enchant") && args[1].equalsIgnoreCase("add")) {
                    return getOnlinePlayerNames();
                }
                break;
        }

        // Filter completions based on what the player has typed
        String input = args[args.length - 1].toLowerCase();
        return completions.stream()
                .filter(s -> s.toLowerCase().startsWith(input))
                .sorted()
                .collect(Collectors.toList());
    }

    private List<String> getOnlinePlayerNames() {
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .sorted()
                .collect(Collectors.toList());
    }
}