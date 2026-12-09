package skyxnetwork.miningTycoon.managers;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects the account and mining stats shown by the Java and Bedrock My Stats
 * screens. Keeping the formatting here avoids the two UIs drifting apart.
 */
public class PlayerStatsService {

    private final MiningTycoon plugin;

    public PlayerStatsService(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public List<String> progression(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<String> lines = new ArrayList<>();
        lines.add("§7Level: §e" + data.getLevel());
        lines.add("§7EXP: §b" + NumberFormatter.format(data.getExperience())
                + "§7/§b" + NumberFormatter.format(data.getExperienceNeeded()));
        lines.add("§7Rebirth EXP bonus: §a" + data.getExpMultiplierDisplay());
        lines.add("§7Prestige: §d" + data.getPrestige());
        lines.add("§7Rebirth points: §6" + data.getRebirthPoints());
        lines.add("§7Ranks: §eLevel " + rank(LeaderboardService.Type.LEVEL, player)
                + " §8| §dPrestige " + rank(LeaderboardService.Type.PRESTIGE, player)
                + " §8| §5Rebirth " + rank(LeaderboardService.Type.REBIRTH, player));
        return lines;
    }

    public List<String> economy(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<String> lines = new ArrayList<>();
        lines.add("§7Balance: §6" + NumberFormatter.format(
                plugin.getEconomyManager().getBalance(player)));
        lines.add("§7Money earned: §6" + NumberFormatter.format(data.getTotalMoneyEarned()));
        lines.add("§7Zentium: §d" + NumberFormatter.format(
                plugin.getZentiumShopManager().getBalance(player)));
        lines.add("§7Zentium earned: §d" + NumberFormatter.format(data.getTotalZentiumEarned()));
        lines.add("§7Ranks: §6Money " + rank(LeaderboardService.Type.MONEY_EARNED, player)
                + " §8| §dZentium " + rank(LeaderboardService.Type.ZENTIUM, player));
        return lines;
    }

    public List<String> pickaxe(Player player) {
        ItemStack held = player.getInventory().getItemInMainHand();
        String pickaxeId = plugin.getItemManager().getPickaxeId(held);
        MiningBonusManager bonuses = plugin.getMiningBonusManager();
        List<String> lines = new ArrayList<>();
        lines.add("§7Held: §f" + (pickaxeId == null
                ? "None" : plugin.getCollectionLogManager().prettyItemName(held)));
        lines.add("§7Path: " + (pickaxeId == null ? "§8None"
                : "§d" + plugin.getPickaxeSpecializationManager().getType(held).label()));
        lines.add("§7EXP bonus: §a+" + percent(bonuses.getExpMultiplier(player, held)));
        lines.add("§7Coins bonus: §6+" + percent(bonuses.getCoinMultiplier(player, held)));
        lines.add("§7Lucky chance: §e" + bonuses.getLuckyChance(player, held) + "%");
        lines.add("§7Vein chance: §b" + bonuses.getVeinChance(player, held) + "%");
        int haste = bonuses.getPermanentHasteLevel(player, held);
        lines.add("§7Permanent Haste: §e" + (haste > 0 ? roman(haste) : "None"));
        return lines;
    }

    public List<String> armor(Player player) {
        ArmorSetBonusManager.Bonuses bonuses =
                plugin.getArmorSetBonusManager().getBonuses(player);
        List<String> lines = new ArrayList<>();
        if (bonuses.pieces() <= 0) {
            lines.add("§7No active armor set");
            return lines;
        }
        lines.add("§7Set: §f" + bonuses.setName());
        lines.add("§7Pieces: §e" + bonuses.pieces() + "§7/§e3");
        lines.add("§7EXP bonus: §a+" + percent(bonuses.expMultiplier()));
        lines.add("§7Coins bonus: §6+" + percent(bonuses.moneyMultiplier()));
        lines.add("§7Haste: §e" + (bonuses.hasteLevel() > 0
                ? roman(bonuses.hasteLevel()) : "None"));
        lines.add("§7Lucky chance: §e" + NumberFormatter.format(bonuses.luckyChance()) + "%");
        return lines;
    }

    public List<String> rebirth(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        RebirthForgeManager forge = plugin.getRebirthForgeManager();
        int cores = forge.getCores(data);
        List<String> lines = new ArrayList<>();
        lines.add("§7Cores: §5" + cores + "§7/§5" + RebirthForgeManager.MAX_CORES);
        lines.add("§7Core bonus: §a+" + NumberFormatter.format(
                forge.getCoreExpBonus(data) * 100) + "% EXP, §6+"
                + NumberFormatter.format(forge.getCoreCoinBonus(data) * 100) + "% coins");
        lines.add("§7Fragments: §5" + forge.countFragments(player));
        lines.add("§7Completed rebirths: §e" + data.getCompletedRebirths().size() + "§7/§e5");
        lines.add("§7Forge: §e/reforge");
        return lines;
    }

    public List<String> zentium(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        ZentiumShopManager shop = plugin.getZentiumShopManager();
        List<String> lines = new ArrayList<>();
        for (ZentiumShopManager.Upgrade upgrade : ZentiumShopManager.Upgrade.values()) {
            lines.add("§7" + upgrade.label() + ": §eRank " + shop.getRank(data, upgrade)
                    + " §8(+§e" + NumberFormatter.format(shop.getBonus(data, upgrade))
                    + "% §7" + upgrade.stat() + "§8)");
        }
        return lines;
    }

    public List<String> pet(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        ItemStack helmet = player.getInventory().getHelmet();
        String petId = helmet == null ? null : plugin.getItemManager().getPetId(helmet);
        List<String> lines = new ArrayList<>();
        if (petId == null) {
            lines.add("§7No pet equipped");
            return lines;
        }
        int level = plugin.getPetLevelManager().getLevel(helmet);
        int needed = plugin.getPetLevelManager().getExperienceNeeded(level);
        lines.add("§7Pet: §d" + plugin.getPetLevelManager().getPetName(petId));
        lines.add("§7Level: §e" + level + "§7/§e" + plugin.getPetLevelManager().getMaxLevel());
        lines.add("§7Stage: §d" + plugin.getPetLevelManager().getStageName(
                plugin.getPetLevelManager().getStage(level)));
        lines.add("§7EXP: " + (needed > 0
                ? "§e" + NumberFormatter.format(plugin.getPetLevelManager().getExperience(helmet))
                + "§7/§e" + NumberFormatter.format(needed)
                : "§aMAX"));
        lines.add("§7Bonus: §3+" + NumberFormatter.format(
                plugin.getPetLevelManager().getExpBonus(helmet)) + "✦ §8| §6+"
                + NumberFormatter.format(plugin.getPetLevelManager().getMoneyBonus(helmet)) + "⛁");
        return lines;
    }

    public List<String> misc(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        CollectionLogManager.Progress progress = plugin.getCollectionLogManager().getProgress(player);
        List<String> lines = new ArrayList<>();
        lines.add("§7Mastery stars: §b" + plugin.getMineMasteryManager().getStars(data)
                + "§7/§b" + plugin.getMineMasteryManager().getMaxStars());
        lines.add("§7Mastery bonus: §a+" + NumberFormatter.format(
                (plugin.getMineMasteryManager().getGlobalMultiplier(data) - 1.0) * 100) + "%");
        lines.add("§7Mines: §e" + progress.mines() + "§7/§e" + progress.minesTotal()
                + " §8| §7Pickaxes: §e" + progress.pickaxes() + "§7/§e" + progress.pickaxesTotal());
        lines.add("§7Sets: §e" + progress.armorSets() + "§7/§e" + progress.armorSetsTotal()
                + " §8| §7Pets: §e" + progress.pets() + "§7/§e" + progress.petsTotal());
        int claimed = plugin.getDailyContractManager().claimedCount(data);
        lines.add("§7Contracts: §e" + claimed + "§7/§e"
                + DailyContractManager.CONTRACT_COUNT + " claimed");
        lines.add("§7AFK time: §e" + plugin.getAfkManager().getDetailedAfkTime(player.getUniqueId()));
        lines.add("§7Playtime: §e" + plugin.getLeaderboardService()
                .playtime(player.getUniqueId()));
        lines.add("§7Ranks: §eAFK " + rank(LeaderboardService.Type.AFK, player)
                + " §8| §7Playtime " + rank(LeaderboardService.Type.PLAYTIME, player));
        return lines;
    }

    private String rank(LeaderboardService.Type type, Player player) {
        int rank = plugin.getLeaderboardService().rank(type, player.getUniqueId());
        return rank > 0 ? "#" + rank : "Unranked";
    }

    private String percent(double multiplier) {
        return NumberFormatter.format((multiplier - 1.0) * 100.0) + "%";
    }

    private String roman(int value) {
        return switch (value) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            default -> String.valueOf(value);
        };
    }
}
