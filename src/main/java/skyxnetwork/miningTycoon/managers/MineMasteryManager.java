package skyxnetwork.miningTycoon.managers;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.ActionBarUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Per-mine mastery progression. Every mine has five tiers; the total stars
 * across all 40 mines provide a small account-wide reward multiplier.
 */
public class MineMasteryManager {

    private final MiningTycoon plugin;
    private List<Integer> thresholds = new ArrayList<>();
    private double bonusPerStar = 0.001;

    public MineMasteryManager(MiningTycoon plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        List<Integer> configured = plugin.getConfig().getIntegerList("mastery.thresholds");
        if (configured.isEmpty()) {
            configured = List.of(50, 250, 1000, 5000, 15000);
        }
        thresholds = new ArrayList<>(configured);
        thresholds.sort(Integer::compareTo);
        bonusPerStar = plugin.getConfig().getDouble("mastery.bonus-per-star", 0.001);
    }

    public boolean isEnabled() {
        return plugin.getConfig().getBoolean("mastery.enabled", true);
    }

    public int getTier(PlayerData data, int zone) {
        int blocks = data.getMineBlocks(zone);
        int tier = 0;
        for (int threshold : thresholds) {
            if (blocks >= threshold) {
                tier++;
            }
        }
        return tier;
    }

    public int getMaxTier() {
        return thresholds.size();
    }

    public int getNextThreshold(PlayerData data, int zone) {
        int tier = getTier(data, zone);
        return tier >= thresholds.size() ? -1 : thresholds.get(tier);
    }

    public int getStars(PlayerData data) {
        int stars = 0;
        for (int zone = 1; zone <= 40; zone++) {
            stars += getTier(data, zone);
        }
        return stars;
    }

    public int getMaxStars() {
        return 40 * getMaxTier();
    }

    public double getGlobalMultiplier(PlayerData data) {
        if (!isEnabled()) {
            return 1.0;
        }
        return 1.0 + Math.min(getStars(data), getMaxStars()) * bonusPerStar;
    }

    public void recordMine(Player player, int zone) {
        if (!isEnabled() || zone <= 0 || zone > 40) {
            return;
        }
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int before = getTier(data, zone);
        data.addMineBlocks(zone, 1);
        plugin.getCollectionLogManager().discoverMine(player, zone);
        int after = getTier(data, zone);
        if (after > before) {
            String name = plugin.getCollectionLogManager().getMineName(zone);
            int stars = getStars(data);
            double bonus = (getGlobalMultiplier(data) - 1) * 100;
            ActionBarUtil.sendActionBar(player, "§bMine Mastery §8» §f" + name
                    + " §7tier §e" + after + "§7/§e" + getMaxTier()
                    + " §8(" + String.format("%.1f", bonus) + "% global)");
            player.sendMessage("§b§lMINE MASTERY §8» §f" + name
                    + " §7reached §bTier " + after + " §7and earned §e1 star§7. §8(§e"
                    + stars + "§7/§e" + getMaxStars() + " stars, §a+"
                    + String.format("%.1f", bonus) + "% §7global bonus§8)");
            if (after >= getMaxTier()) {
                player.sendMessage("§b§lMINE MASTERY §8» §aMine mastered: §f" + name
                        + "§a, all tiers complete!");
            }
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.35f, 1.6f);
        }
    }

    public String getMineName(int zone) {
        return plugin.getCollectionLogManager().getMineName(zone);
    }

    public List<Integer> getThresholds() {
        return new ArrayList<>(thresholds);
    }
}
