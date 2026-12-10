package skyxnetwork.miningTycoon.commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.managers.PlayerWipeManager;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Granular administrator reset command.
 *
 * <p>Usage: {@code /mtwipe <player> --exp --money --confirm} or
 * {@code /miningtycoon wipe <player> --all --confirm}.</p>
 */
public class MiningTycoonWipeCommand implements CommandExecutor, TabCompleter {

    private static final String PREFIX = "§8[§6MiningTycoon§8] ";
    private static final List<String> FLAGS = List.of(
            "--exp", "--level", "--money", "--zentium",
            "--prestige", "--rebirth", "--forge", "--fragments",
            "--collection", "--mines", "--pickaxes", "--armor", "--pets",
            "--mastery", "--contracts", "--zshop", "--afk", "--playtime",
            "--economy", "--all", "--stats",
            "--confirm", "--preview", "--help"
    );

    private final MiningTycoon plugin;
    private final PlayerWipeManager wipeManager;

    public MiningTycoonWipeCommand(MiningTycoon plugin) {
        this.plugin = plugin;
        this.wipeManager = new PlayerWipeManager(plugin);
    }

    public static List<String> flags() {
        return FLAGS;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!canWipe(sender)) {
            sender.sendMessage(PREFIX + "§cYou don't have permission to wipe player stats.");
            return true;
        }
        return execute(sender, args);
    }

    public boolean execute(CommandSender sender, String[] args) {
        if (!canWipe(sender)) {
            sender.sendMessage(PREFIX + "§cYou don't have permission to wipe player stats.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendUsage(sender);
            return true;
        }

        String targetName = args[0];
        boolean confirm = false;
        boolean preview = false;
        Set<PlayerWipeManager.Category> categories =
                EnumSet.noneOf(PlayerWipeManager.Category.class);
        List<String> invalid = new ArrayList<>();

        for (int i = 1; i < args.length; i++) {
            for (String raw : args[i].split(",")) {
                String token = raw.trim().toLowerCase(Locale.ROOT);
                while (token.startsWith("-")) {
                    token = token.substring(1);
                }
                if (token.isEmpty()) {
                    continue;
                }
                switch (token) {
                    case "confirm" -> confirm = true;
                    case "preview", "dryrun", "dry-run" -> preview = true;
                    case "help" -> {
                        sendUsage(sender);
                        return true;
                    }
                    case "all", "everything", "stats" ->
                            categories.addAll(EnumSet.allOf(PlayerWipeManager.Category.class));
                    case "economy" -> {
                        categories.add(PlayerWipeManager.Category.MONEY);
                        categories.add(PlayerWipeManager.Category.ZENTIUM);
                    }
                    default -> {
                        PlayerWipeManager.Category category =
                                PlayerWipeManager.Category.fromInput(token);
                        if (category == null) {
                            invalid.add(token);
                        } else {
                            categories.add(category);
                        }
                    }
                }
            }
        }

        if (!invalid.isEmpty()) {
            sender.sendMessage(PREFIX + "§cUnknown parameter(s): §f"
                    + String.join(", ", invalid));
            sender.sendMessage(PREFIX + "§7Use §e/mtwipe help §7for the flag list.");
            return true;
        }
        if (categories.isEmpty()) {
            sender.sendMessage(PREFIX + "§cChoose at least one stat or use §e--all§c.");
            sendUsage(sender);
            return true;
        }

        Player online = Bukkit.getPlayerExact(targetName);
        OfflinePlayer target = online;
        if (target == null) {
            OfflinePlayer offline = Bukkit.getOfflinePlayer(targetName);
            boolean hasData = plugin.getPlayerDataManager().getAllPlayerData()
                    .containsKey(offline.getUniqueId())
                    || plugin.getDataStorage().hasPlayerData(offline.getUniqueId());
            if (!hasData) {
                sender.sendMessage(PREFIX + "§cNo MiningTycoon data found for §f"
                        + targetName + "§c.");
                return true;
            }
            target = offline;
        }

        PlayerData data = plugin.getPlayerDataManager().getAllPlayerData()
                .get(target.getUniqueId());
        if (data == null) {
            data = plugin.getDataStorage().loadPlayerData(target.getUniqueId());
            plugin.getPlayerDataManager().getAllPlayerData()
                    .put(target.getUniqueId(), data);
        }

        String displayName = target.getName() != null ? target.getName() : targetName;
        String labels = labels(categories);

        if (preview || !confirm) {
            sender.sendMessage(PREFIX + "§ePreview for §f" + displayName + "§e: §f" + labels);
            sender.sendMessage(PREFIX + "§7Nothing was changed. Add §e--confirm§7 to apply.");
            return true;
        }

        PlayerWipeManager.WipeReport report = wipeManager.wipe(target, data, categories);
        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        sender.sendMessage("§6§lMiningTycoon Wipe");
        sender.sendMessage("§7Player: §f" + displayName);
        sender.sendMessage("§7Wiped: §f" + labels(report.applied()));
        for (String warning : report.warnings()) {
            sender.sendMessage("§e⚠ §7" + warning);
        }
        sender.sendMessage("§a✔ Data saved and caches refreshed.");
        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        plugin.getLogger().warning("[Wipe] " + sender.getName() + " wiped "
                + labels(report.applied()) + " for " + displayName
                + " (" + target.getUniqueId() + ")");

        Player targetPlayer = target.getPlayer();
        if (targetPlayer != null && targetPlayer.isOnline()) {
            targetPlayer.sendMessage("§cAn administrator reset some of your MiningTycoon stats.");
        }
        return true;
    }

    private boolean canWipe(CommandSender sender) {
        return sender.hasPermission("miningtycoon.wipe")
                || sender.hasPermission("miningtycoon.admin");
    }

    private String labels(Set<PlayerWipeManager.Category> categories) {
        return categories.stream()
                .map(PlayerWipeManager.Category::key)
                .collect(Collectors.joining(", "));
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        sender.sendMessage("§6§lMiningTycoon Wipe");
        sender.sendMessage("§e/mtwipe <player> <flags...>");
        sender.sendMessage("§e/miningtycoon wipe <player> <flags...>");
        sender.sendMessage("");
        sender.sendMessage("§7Progression: §f--exp --level --prestige --rebirth --forge --fragments");
        sender.sendMessage("§7Economy: §f--money --zentium --economy");
        sender.sendMessage("§7Collection: §f--collection --mines --pickaxes --armor --pets");
        sender.sendMessage("§7Other: §f--mastery --contracts --zshop --afk --playtime");
        sender.sendMessage("§7Everything: §f--all");
        sender.sendMessage("§7Apply: §f--confirm §7| Preview: §f--preview");
        sender.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        if (!canWipe(sender)) {
            return List.of();
        }
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase(Locale.ROOT)
                            .startsWith(args[0].toLowerCase(Locale.ROOT)))
                    .sorted()
                    .collect(Collectors.toList());
        }
        String input = args[args.length - 1].toLowerCase(Locale.ROOT);
        return FLAGS.stream()
                .filter(flag -> flag.startsWith(input))
                .sorted()
                .collect(Collectors.toList());
    }
}
