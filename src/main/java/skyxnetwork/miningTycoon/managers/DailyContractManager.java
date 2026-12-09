package skyxnetwork.miningTycoon.managers;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Daily contract system. Each player gets three objectives per day: mine a
 * number of ore blocks anywhere, mine a number of ore blocks in a chosen mine,
 * and visit a number of different mines. Completing all three unlocks a bonus.
 */
public class DailyContractManager {

    public static final int CONTRACT_COUNT = 3;
    private static final double MIN_CONTRACT_COINS = 1000.0;
    private static final double MAX_BASE_CONTRACT_COINS = 250_000_000_000.0;

    public enum Type {
        ORE_RUSH("Ore Rush", Material.DIAMOND_PICKAXE),
        MINE_ZONE("Mine Specialist", Material.IRON_PICKAXE),
        MINE_TOUR("Mine Tour", Material.COMPASS);

        private final String label;
        private final Material icon;

        Type(String label, Material icon) {
            this.label = label;
            this.icon = icon;
        }

        public String label() {
            return label;
        }

        public Material icon() {
            return icon;
        }

        public static Type fromKey(String key) {
            if (key == null) {
                return ORE_RUSH;
            }
            try {
                return valueOf(key.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                return ORE_RUSH;
            }
        }
    }

    private final MiningTycoon plugin;
    private ZoneId zoneId = ZoneId.of("UTC");

    public DailyContractManager(MiningTycoon plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        String configured = plugin.getConfig().getString("contracts.timezone", "UTC");
        try {
            zoneId = ZoneId.of(configured == null ? "UTC" : configured);
        } catch (Exception ignored) {
            zoneId = ZoneId.of("UTC");
        }
    }

    public boolean isEnabled() {
        return plugin.getConfig().getBoolean("contracts.enabled", true);
    }

    public String today() {
        return LocalDate.now(zoneId).toString();
    }

    public long secondsUntilReset() {
        ZonedDateTime now = ZonedDateTime.now(zoneId);
        ZonedDateTime next = now.toLocalDate().plusDays(1).atStartOfDay(zoneId);
        return Math.max(0, Duration.between(now, next).getSeconds());
    }

    public void ensureDaily(Player player) {
        if (!isEnabled()) {
            return;
        }
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        String today = today();
        if (today.equals(data.getContractDate())
                && data.getDailyContracts().size() == CONTRACT_COUNT) {
            return;
        }

        boolean returning = !data.getContractDate().isBlank();
        generate(player, data, today);
        player.sendMessage(returning
                ? "§b§lDAILY CONTRACTS §8» §aNew contracts are ready! §7Open §e/contracts"
                : "§b§lDAILY CONTRACTS §8» §aYour daily contracts are ready! §7Open §e/contracts");
    }

    private void generate(Player player, PlayerData data, String date) {
        int level = Math.max(1, data.getLevel());
        int highest = highestAccessibleZone(player);

        int oreTarget = 120 + 3 * level;
        int zoneTarget = 60 + level;
        int tourTarget = 3 + Math.min(level / 100, 7);

        double balance = plugin.getEconomyManager().isEnabled()
                ? Math.max(0.0, plugin.getEconomyManager().getBalance(player))
                : 0.0;
        double wealth = Math.max(balance, data.getTotalMoneyEarned());
        double baseCoins = Math.max(MIN_CONTRACT_COINS,
                Math.min(MAX_BASE_CONTRACT_COINS, Math.max(10.0 * level * level, wealth * 0.02)));
        double baseExp = Math.max(200.0, data.getExperienceNeeded() * 0.04);
        int zone = pickZone(player, highest);

        List<PlayerData.ContractState> contracts = new ArrayList<>();
        contracts.add(new PlayerData.ContractState("ORE_RUSH", oreTarget, 0,
                baseCoins, baseExp));
        contracts.add(new PlayerData.ContractState("MINE_ZONE", zoneTarget, zone,
                baseCoins * 1.2, baseExp * 1.15));
        contracts.add(new PlayerData.ContractState("MINE_TOUR", tourTarget, 0,
                baseCoins * 1.5, baseExp * 1.4));

        data.setContractDate(date);
        data.setDailyContracts(contracts);
        data.setContractBonusClaimed(false);
    }

    private int highestAccessibleZone(Player player) {
        int highest = 1;
        for (int zone = 1; zone <= 40; zone++) {
            if (plugin.getZoneManager().hasZoneAccess(player, zone)) {
                highest = zone;
            }
        }
        return highest;
    }

    private int pickZone(Player player, int highest) {
        int low = Math.max(1, highest - 4);
        int span = highest - low + 1;
        long seed = player.getUniqueId().getMostSignificantBits()
                ^ LocalDate.now(zoneId).toEpochDay();
        return low + new Random(seed).nextInt(Math.max(1, span));
    }

    /**
     * Advances every active contract for one ore block mined in the given zone.
     */
    public void recordMine(Player player, int zone) {
        if (!isEnabled() || zone <= 0 || zone > 40) {
            return;
        }
        ensureDaily(player);
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        for (PlayerData.ContractState contract : data.getDailyContracts()) {
            if (contract.isClaimed() || contract.getProgress() >= contract.getTarget()) {
                continue;
            }
            int before = contract.getProgress();
            Type type = Type.fromKey(contract.getType());
            switch (type) {
                case ORE_RUSH -> contract.setProgress(before + 1);
                case MINE_ZONE -> {
                    if (contract.getZone() == zone) {
                        contract.setProgress(before + 1);
                    }
                }
                case MINE_TOUR -> {
                    if (contract.getVisitedZones().add(zone)) {
                        contract.setProgress(before + 1);
                    }
                }
            }
            if (contract.getProgress() > before
                    && contract.getProgress() >= contract.getTarget()) {
                player.sendMessage("§b§lDAILY CONTRACT §8» §aComplete! §f" + type.label()
                        + " §7is ready to claim. §e/contracts");
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.4f, 1.3f);
            }
        }
    }

    public boolean claim(Player player, int index) {
        if (!isEnabled()) {
            return false;
        }
        ensureDaily(player);
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<PlayerData.ContractState> contracts = data.getDailyContracts();
        if (index < 0 || index >= contracts.size()) {
            return false;
        }

        PlayerData.ContractState contract = contracts.get(index);
        if (contract.isClaimed() || contract.getProgress() < contract.getTarget()) {
            return false;
        }

        contract.setClaimed(true);
        if (plugin.getEconomyManager().isEnabled()) {
            plugin.getEconomyManager().giveMoney(player, contract.getRewardCoins());
        }
        data.addExperience(contract.getRewardExp());
        plugin.getPlayerDataManager().checkLevelUp(player);

        Type type = Type.fromKey(contract.getType());
        player.sendMessage("§b§lDAILY CONTRACT §8» §aClaimed §f" + type.label()
                + " §7for §e" + NumberFormatter.format(contract.getRewardExp()) + " EXP §7and §6"
                + NumberFormatter.format(contract.getRewardCoins()) + " coins§7.");
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.5f);

        if (allClaimed(data) && !data.isContractBonusClaimed()) {
            player.sendMessage("§b§lDAILY CONTRACTS §8» §dAll 3 contracts claimed! "
                    + "§7Open §e/contracts §7to claim the daily bonus.");
        }
        return true;
    }

    public boolean claimBonus(Player player) {
        if (!isEnabled()) {
            return false;
        }
        ensureDaily(player);
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data.isContractBonusClaimed() || !allClaimed(data)) {
            return false;
        }

        data.setContractBonusClaimed(true);
        double exp = bonusExp(data);
        double coins = bonusCoins(data);
        if (plugin.getEconomyManager().isEnabled()) {
            plugin.getEconomyManager().giveMoney(player, coins);
        }
        data.addExperience(exp);
        plugin.getPlayerDataManager().checkLevelUp(player);

        player.sendMessage("§b§lDAILY BONUS §8» §aClaimed §7for §e"
                + NumberFormatter.format(exp) + " EXP §7and §6"
                + NumberFormatter.format(coins) + " coins§7.");
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.6f, 1.7f);
        return true;
    }

    public boolean allClaimed(PlayerData data) {
        if (data.getDailyContracts().size() < CONTRACT_COUNT) {
            return false;
        }
        for (PlayerData.ContractState contract : data.getDailyContracts()) {
            if (!contract.isClaimed()) {
                return false;
            }
        }
        return true;
    }

    public int claimedCount(PlayerData data) {
        int claimed = 0;
        for (PlayerData.ContractState contract : data.getDailyContracts()) {
            if (contract.isClaimed()) {
                claimed++;
            }
        }
        return claimed;
    }

    public double bonusExp(PlayerData data) {
        return Math.max(500.0, data.getExperienceNeeded() * 0.10);
    }

    public double bonusCoins(PlayerData data) {
        double sum = 0.0;
        for (PlayerData.ContractState contract : data.getDailyContracts()) {
            sum += contract.getRewardCoins();
        }
        if (sum <= 0.0) {
            return Math.max(3000.0, 30.0 * data.getLevel() * data.getLevel());
        }
        return Math.max(3000.0, sum * 1.5);
    }

    public String describe(PlayerData.ContractState contract) {
        Type type = Type.fromKey(contract.getType());
        return switch (type) {
            case ORE_RUSH -> "Mine " + contract.getTarget() + " ore blocks anywhere.";
            case MINE_ZONE -> "Mine " + contract.getTarget()
                    + " ore blocks in " + plugin.getCollectionLogManager().getMineName(contract.getZone()) + ".";
            case MINE_TOUR -> "Mine in " + contract.getTarget() + " different mines.";
        };
    }
}
