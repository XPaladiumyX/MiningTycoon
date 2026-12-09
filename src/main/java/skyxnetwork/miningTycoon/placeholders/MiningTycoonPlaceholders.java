package skyxnetwork.miningTycoon.placeholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.*;
import java.util.stream.Collectors;

public class MiningTycoonPlaceholders extends PlaceholderExpansion {

    private final MiningTycoon plugin;

    public MiningTycoonPlaceholders(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override @NotNull
    public String getIdentifier() { return "miningtycoon"; }

    @Override @NotNull
    public String getAuthor() { return "XPaladiumyX"; }

    @Override @NotNull
    public String getVersion() { return plugin.getDescription().getVersion(); }

    @Override
    public boolean persist() { return true; }

    public List<String> getAllPlaceholders() {
        return Arrays.asList(
            "%miningtycoon_level_current%",
            "%miningtycoon_level_display%",
            "%miningtycoon_exp_current%",
            "%miningtycoon_exp_needed%",
            "%miningtycoon_exp_display%",
            "%miningtycoon_exp_progress%",
            "%miningtycoon_exp_percent%",
            "%miningtycoon_prestige_current%",
            "%miningtycoon_prestige_display%",
            "%miningtycoon_afk_time%",
            "%miningtycoon_afk_time_detailed%",
            "%miningtycoon_afk_time_seconds%",
            "%miningtycoon_afk_rank%",
            "%miningtycoon_afk_status%",
            "%miningtycoon_afk_top_1% → _10%",
            "%miningtycoon_level_top_1% → _10%",
            "%miningtycoon_prestige_top_1% → _10%",
            "%miningtycoon_rebirth_top_1% → _10%",
            "%miningtycoon_money_top_1% → _10%",
            "%miningtycoon_balance_top_1% → _10%",
            "%miningtycoon_zentium_top_1% → _10%",
            "%miningtycoon_zentium_balance_top_1% → _10%",
            "%miningtycoon_money_earned%",
            "%miningtycoon_money_balance%",
            "%miningtycoon_zentium_earned%",
            "%miningtycoon_zentium_balance%"
        );
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String identifier) {
        String lower = identifier.toLowerCase();
        boolean isTop = lower.startsWith("level_top_") || lower.startsWith("prestige_top_")
                || lower.startsWith("rebirth_top_") || lower.startsWith("afk_top_")
                || lower.startsWith("money_top_") || lower.startsWith("balance_top_")
                || lower.startsWith("zentium_top_") || lower.startsWith("zentium_balance_top_");

        if (player == null && !isTop) {
            return "";
        }

        // Player-specific placeholders
        if (player != null) {
            PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

            switch (lower) {
                case "level_current": return String.valueOf(data.getLevel());
                case "level_display": return getLevelDisplay(data.getLevel());
                case "exp_current": return NumberFormatter.format(data.getExperience());
                case "exp_needed": return NumberFormatter.format(data.getExperienceNeeded());
                case "exp_display": return NumberFormatter.format(data.getExperience()) + "/" + NumberFormatter.format(data.getExperienceNeeded()) + "✦";
                case "exp_progress": return getProgressBar(data);
                case "exp_percent":
                    int pct = (int) ((data.getExperience() / data.getExperienceNeeded()) * 100);
                    return String.valueOf(Math.min(pct, 100));
                case "prestige_current":
                case "prestige":
                    return String.valueOf(data.getPrestige());
                case "prestige_display":
                    return plugin.getPrestigeManager().getPrestigeDisplay(data.getPrestige());
                case "rebirth_points":
                    return String.valueOf(data.getRebirthPoints());
                case "exp_multiplier":
                    return data.getExpMultiplierDisplay();
                case "afk_time":
                    return plugin.getAfkManager().getFormattedAfkTime(player.getUniqueId());
                case "afk_time_detailed":
                    return plugin.getAfkManager().getDetailedAfkTime(player.getUniqueId());
                case "afk_time_seconds":
                    return String.valueOf(plugin.getAfkManager().getPlayerAfkTime(player.getUniqueId()));
                case "afk_rank":
                    int rank = plugin.getAfkManager().getPlayerRank(player.getUniqueId());
                    return rank > 0 ? String.valueOf(rank) : "N/A";
                case "afk_status":
                    return plugin.getAfkManager().getAfkStatusForPlaceholder(player.getUniqueId());
                case "level_rank":
                    return String.valueOf(getLevelRank(player.getUniqueId()));
                case "prestige_rank":
                    return String.valueOf(getPrestigeRank(player.getUniqueId()));
                case "money_earned":
                    return NumberFormatter.format(data.getTotalMoneyEarned());
                case "money_balance":
                    return NumberFormatter.format(getLiveBalance(player));
                case "zentium_earned":
                    return NumberFormatter.format(data.getTotalZentiumEarned());
                case "zentium_balance":
                    return NumberFormatter.format(data.getLastKnownZentium());
            }
        }

        // Top placeholders (global, no player required)
        if (lower.startsWith("afk_top_")) return getTopPlaceholder(lower, "afk");
        if (lower.startsWith("level_top_")) return getTopPlaceholder(lower, "level");
        if (lower.startsWith("prestige_top_")) return getTopPlaceholder(lower, "prestige");
        if (lower.startsWith("rebirth_top_")) return getTopPlaceholder(lower, "rebirth");
        if (lower.startsWith("money_top_")) return getTopPlaceholder(lower, "money");
        if (lower.startsWith("balance_top_")) return getTopPlaceholder(lower, "balance");
        if (lower.startsWith("zentium_top_")) return getTopPlaceholder(lower, "zentium");
        if (lower.startsWith("zentium_balance_top_")) return getTopPlaceholder(lower, "zentium_balance");

        return null;
    }

    private String getTopPlaceholder(String identifier, String type) {
        int position = extractPosition(identifier);
        if (position < 1 || position > 10) return "";

        List<Map.Entry<UUID, ?>> topList;

        switch (type) {
            case "afk":
                var afkTop = plugin.getAfkManager().getTopAfkPlayers(10);
                if (position > afkTop.size()) return "§7" + position + ". §c-";
                var afkEntry = afkTop.get(position - 1);
                return "§7" + position + ". §e" + plugin.getAfkManager().getPlayerName(afkEntry.getKey()) + " §7" + plugin.getAfkManager().getFormattedAfkTime(afkEntry.getKey());

            case "level":
                var lvlData = getTopLevelEntries(10);
                if (position > lvlData.size()) return "§7" + position + ". §c-";
                var lvl = lvlData.get(position - 1);
                return "§7" + position + ". §e" + getPlayerName(lvl.getUuid()) + " §6Lv " + lvl.getLevel();

            case "prestige":
                var presData = getTopPrestigeEntries(10);
                if (position > presData.size()) return "§7" + position + ". §c-";
                var pres = presData.get(position - 1);
                return "§7" + position + ". §e" + getPlayerName(pres.getUuid()) + " §d✾ " + pres.getPrestige();

            case "rebirth":
                var rbData = getTopRebirthEntries(10);
                if (position > rbData.size()) return "§7" + position + ". §c-";
                var rb = rbData.get(position - 1);
                return "§7" + position + ". §e" + getPlayerName(rb.getUuid()) + " §5✪ " + rb.getRebirthPoints();

            case "money":
                var moneyData = getTopMoneyEntries(10);
                if (position > moneyData.size()) return "§7" + position + ". §c-";
                var mEntry = moneyData.get(position - 1);
                return "§7" + position + ". §e" + getPlayerName(mEntry.getUuid()) + " §6" + NumberFormatter.format(mEntry.getTotalMoneyEarned()) + "⛁";

            case "balance":
                var balData = getTopBalanceEntries(10);
                if (position > balData.size()) return "§7" + position + ". §c-";
                var bEntry = balData.get(position - 1);
                double liveBal = getLiveBalanceForUuid(bEntry.getUuid());
                if (liveBal >= 0) return "§7" + position + ". §e" + getPlayerName(bEntry.getUuid()) + " §6" + NumberFormatter.format(liveBal) + "⛁";
                return "§7" + position + ". §e" + getPlayerName(bEntry.getUuid()) + " §6" + NumberFormatter.format(bEntry.getLastKnownBalance()) + "⛁";

            case "zentium":
                var zData = getTopZentiumEarnedEntries(10);
                if (position > zData.size()) return "§7" + position + ". §c-";
                var zEntry = zData.get(position - 1);
                return "§7" + position + ". §e" + getPlayerName(zEntry.getUuid()) + " §b" + NumberFormatter.format(zEntry.getTotalZentiumEarned()) + "✧";

            case "zentium_balance":
                var zbData = getTopZentiumBalanceEntries(10);
                if (position > zbData.size()) return "§7" + position + ". §c-";
                var zbEntry = zbData.get(position - 1);
                double liveZent = getLiveZentiumForUuid(zbEntry.getUuid());
                if (liveZent >= 0) return "§7" + position + ". §e" + getPlayerName(zbEntry.getUuid()) + " §b" + NumberFormatter.format(liveZent) + "✧";
                return "§7" + position + ". §e" + getPlayerName(zbEntry.getUuid()) + " §b" + NumberFormatter.format(zbEntry.getLastKnownZentium()) + "✧";

            default:
                return "";
        }
    }

    private int extractPosition(String identifier) {
        try {
            return Integer.parseInt(identifier.substring(identifier.lastIndexOf('_') + 1));
        } catch (Exception e) { return -1; }
    }

    private List<PlayerData> getTopLevelEntries(int limit) {
        return plugin.getPlayerDataManager().getAllPlayerData().values().stream()
                .sorted((a, b) -> Integer.compare(b.getLevel(), a.getLevel()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<PlayerData> getTopPrestigeEntries(int limit) {
        return plugin.getPlayerDataManager().getAllPlayerData().values().stream()
                .sorted((a, b) -> Integer.compare(b.getPrestige(), a.getPrestige()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<PlayerData> getTopMoneyEntries(int limit) {
        return plugin.getPlayerDataManager().getAllPlayerData().values().stream()
                .sorted((a, b) -> Double.compare(b.getTotalMoneyEarned(), a.getTotalMoneyEarned()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<PlayerData> getTopBalanceEntries(int limit) {
        return plugin.getPlayerDataManager().getAllPlayerData().values().stream()
                .sorted((a, b) -> Double.compare(b.getLastKnownBalance(), a.getLastKnownBalance()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<PlayerData> getTopZentiumEarnedEntries(int limit) {
        return plugin.getPlayerDataManager().getAllPlayerData().values().stream()
                .sorted((a, b) -> Double.compare(b.getTotalZentiumEarned(), a.getTotalZentiumEarned()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<PlayerData> getTopZentiumBalanceEntries(int limit) {
        return plugin.getPlayerDataManager().getAllPlayerData().values().stream()
                .sorted((a, b) -> Double.compare(b.getLastKnownZentium(), a.getLastKnownZentium()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<PlayerData> getTopRebirthEntries(int limit) {
        return plugin.getPlayerDataManager().getAllPlayerData().values().stream()
                .sorted((a, b) -> Integer.compare(b.getRebirthPoints(), a.getRebirthPoints()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private double getLiveBalance(Player player) {
        return plugin.getEconomyManager().getBalance(player);
    }

    private double getLiveBalanceForUuid(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null && player.isOnline()) {
            return plugin.getEconomyManager().getBalance(player);
        }
        return -1;
    }

    private double getLiveZentiumForUuid(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null && player.isOnline()) {
            try {
                String raw = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, "%excellenteconomy_balance_raw_zentium%");
                if (raw != null && !raw.contains("%")) {
                    return Double.parseDouble(raw.replaceAll("[^0-9.]", ""));
                }
            } catch (Exception ignored) {}
        }
        return -1;
    }

    private int getLevelRank(UUID uuid) {
        var sorted = plugin.getPlayerDataManager().getAllPlayerData().values().stream()
                .sorted((a, b) -> Integer.compare(b.getLevel(), a.getLevel()))
                .collect(Collectors.toList());
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i).getUuid().equals(uuid)) return i + 1;
        }
        return -1;
    }

    private int getPrestigeRank(UUID uuid) {
        var sorted = plugin.getPlayerDataManager().getAllPlayerData().values().stream()
                .sorted((a, b) -> Integer.compare(b.getPrestige(), a.getPrestige()))
                .collect(Collectors.toList());
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i).getUuid().equals(uuid)) return i + 1;
        }
        return -1;
    }

    private String getPlayerName(UUID uuid) {
        Player p = Bukkit.getPlayer(uuid);
        if (p != null) return p.getName();
        return plugin.getAfkManager().getPlayerName(uuid);
    }

    private String getProgressBar(PlayerData data) {
        double percent = (data.getExperience() / data.getExperienceNeeded()) * 100;
        int filledBars = (int) (percent / 10);
        StringBuilder progress = new StringBuilder("§8[§d");
        for (int i = 0; i < filledBars; i++) progress.append("■");
        progress.append("§7");
        for (int i = 0; i < (10 - filledBars); i++) progress.append("■");
        progress.append("§8]");
        return progress.toString();
    }

    private String getLevelDisplay(int level) {
        String value = level >= 1000 ? (Math.round(level / 10.0) / 100.0) + "k" : String.valueOf(level);
        if (level < 10) return "§7[" + value + "✐]";
        if (level < 50) return "§e[" + value + "✐]";
        if (level < 100) return "§a[" + value + "✐]";
        if (level < 200) return "§b[" + value + "✐]";
        if (level < 300) return "§d[" + value + "✐]";
        if (level < 500) return "§6[" + value + "✐]";
        if (level < 800) return "§c[" + value + "✐]";
        if (level < 1000) return "§e[" + value + "✐]";
        if (level < 1500) return "§5[" + value + "✐]";
        return "§4✴[" + value + "✐]✴";
    }
}
