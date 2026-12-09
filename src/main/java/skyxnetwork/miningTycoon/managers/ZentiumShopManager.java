package skyxnetwork.miningTycoon.managers;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;

/**
 * Permanent Zentium upgrades. Ranks are account-bound and add to the mining
 * reward bonuses through MiningBonusManager.
 */
public class ZentiumShopManager {

    public enum Upgrade {
        FORTUNE("fortune", "Fortune Core", "coins", Material.GOLD_INGOT, "§6",
                10, 100.0, 1.55, 5.0),
        WISDOM("wisdom", "Wisdom Core", "EXP", Material.EXPERIENCE_BOTTLE, "§a",
                10, 100.0, 1.55, 5.0),
        LUCKY("lucky", "Lucky Core", "Lucky Drop", Material.EMERALD, "§e",
                10, 150.0, 1.55, 1.0),
        VEIN("vein", "Vein Core", "VeinMiner", Material.DIAMOND_PICKAXE, "§b",
                5, 200.0, 1.55, 2.0);

        private final String id;
        private final String label;
        private final String stat;
        private final Material icon;
        private final String color;
        private final int maxRank;
        private final double baseCost;
        private final double growth;
        private final double perRank;

        Upgrade(String id, String label, String stat, Material icon, String color,
                int maxRank, double baseCost, double growth, double perRank) {
            this.id = id;
            this.label = label;
            this.stat = stat;
            this.icon = icon;
            this.color = color;
            this.maxRank = maxRank;
            this.baseCost = baseCost;
            this.growth = growth;
            this.perRank = perRank;
        }

        public String id() {
            return id;
        }

        public String label() {
            return label;
        }

        public String stat() {
            return stat;
        }

        public Material icon() {
            return icon;
        }

        public String color() {
            return color;
        }

        public int maxRank() {
            return maxRank;
        }

        public double perRank() {
            return perRank;
        }

        public int cost(int rank) {
            return (int) Math.round(baseCost * Math.pow(growth, Math.max(0, rank)));
        }
    }

    public enum Result {
        SUCCESS,
        MAXED,
        NOT_ENOUGH,
        UNAVAILABLE
    }

    private final MiningTycoon plugin;

    public ZentiumShopManager(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public int getRank(PlayerData data, Upgrade upgrade) {
        return Math.max(0, Math.min(upgrade.maxRank(), data.getZentiumUpgrade(upgrade.id())));
    }

    public int getCost(PlayerData data, Upgrade upgrade) {
        return upgrade.cost(getRank(data, upgrade));
    }

    public double getBonus(PlayerData data, Upgrade upgrade) {
        return getRank(data, upgrade) * upgrade.perRank();
    }

    public double getExpBonus(PlayerData data) {
        return getBonus(data, Upgrade.WISDOM) / 100.0;
    }

    public double getCoinBonus(PlayerData data) {
        return getBonus(data, Upgrade.FORTUNE) / 100.0;
    }

    public double getLuckyBonus(PlayerData data) {
        return getBonus(data, Upgrade.LUCKY);
    }

    public double getVeinBonus(PlayerData data) {
        return getBonus(data, Upgrade.VEIN);
    }

    public double getBalance(Player player) {
        if (plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") == null) {
            return 0.0;
        }
        String[] placeholders = {
                "%excellenteconomy_balance_raw_zentium%",
                "%coinsengine_balance_raw_zentium%"
        };
        for (String placeholder : placeholders) {
            try {
                String raw = PlaceholderAPI.setPlaceholders(player, placeholder);
                if (raw != null && !raw.isBlank() && !raw.contains("%")) {
                    return Double.parseDouble(raw.replaceAll("[^0-9.]", ""));
                }
            } catch (Exception ignored) {
                // Try the next placeholder provider.
            }
        }
        return 0.0;
    }

    public long getTotalEarned(PlayerData data) {
        return Math.round(data.getTotalZentiumEarned());
    }

    public Result buy(Player player, Upgrade upgrade) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int rank = getRank(data, upgrade);
        if (rank >= upgrade.maxRank()) {
            return Result.MAXED;
        }
        int cost = upgrade.cost(rank);
        if (getBalance(player) + 0.001 < cost) {
            return Result.NOT_ENOUGH;
        }
        boolean dispatched = Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                "zentium take " + player.getName() + " " + cost);
        if (!dispatched) {
            return Result.UNAVAILABLE;
        }
        data.setZentiumUpgrade(upgrade.id(), rank + 1);
        plugin.getDataStorage().savePlayerData(player.getUniqueId(), data);
        return Result.SUCCESS;
    }
}
