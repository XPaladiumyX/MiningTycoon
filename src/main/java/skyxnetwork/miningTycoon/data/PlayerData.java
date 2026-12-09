package skyxnetwork.miningTycoon.data;

import org.bukkit.Location;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.utils.LevelCurve;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PlayerData {

    public static final int CURRENT_DATA_VERSION = 3;

    private final UUID uuid;
    private int dataVersion = CURRENT_DATA_VERSION;
    private int level;
    private double experience;
    private double experienceNeeded;
    private int prestige;
    private int rebirthPoints;
    private int rebirthCores;
    private final Set<Integer> completedRebirths = new HashSet<>();
    private final Set<Integer> fragmentRebirths = new HashSet<>();
    private final Set<String> discoveredPickaxes = new HashSet<>();
    private final Set<String> discoveredArmor = new HashSet<>();
    private final Set<String> discoveredPets = new HashSet<>();
    private final Map<String, Integer> petLevels = new HashMap<>();
    private final Map<String, Double> petExperience = new HashMap<>();
    private final Map<String, Integer> zentiumUpgrades = new HashMap<>();
    private final Set<Integer> discoveredMines = new HashSet<>();
    private final Map<Integer, Integer> mineMastery = new HashMap<>();
    private String contractDate = "";
    private final List<ContractState> dailyContracts = new ArrayList<>();
    private boolean contractBonusClaimed;
    private double expMultiplierBonus; // Cumulative from rebirths (e.g., 0.36 = 36%)
    private boolean dropMessagesEnabled;
    private boolean levelUpSoundEnabled;
    private String playerMode; // "player" or "staff"
    private Location lastSafeLocation;
    private boolean inAFKZone;
    private long afkTime;
    private double totalMoneyEarned;
    private double lastKnownBalance;
    private double totalZentiumEarned;
    private double lastKnownZentium;

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.level = 1;
        this.experience = 0;
        this.experienceNeeded = 100;
        this.prestige = 0;
        this.rebirthPoints = 0;
        this.expMultiplierBonus = 0.0;
        this.dropMessagesEnabled = true;
        this.levelUpSoundEnabled = true;
        this.playerMode = "player";
        this.inAFKZone = false;
        this.afkTime = 0;
    }

    // Getters and Setters
    public UUID getUuid() {
        return uuid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public double getExperience() {
        return experience;
    }

    public void setExperience(double experience) {
        this.experience = experience;
    }

    public double addExperience(double amount) {
        if (amount <= 0) {
            return 0;
        }
        this.experience += amount;
        return amount;
    }

    public double getExperienceNeeded() {
        return experienceNeeded;
    }

    public int getDataVersion() {
        return dataVersion;
    }

    public void setDataVersion(int dataVersion) {
        this.dataVersion = dataVersion;
    }

    public void setExperienceNeeded(double experienceNeeded) {
        this.experienceNeeded = experienceNeeded;
    }

    public int getPrestige() {
        return prestige;
    }

    public void setPrestige(int prestige) {
        this.prestige = prestige;
    }

    public void addPrestige(int amount) {
        this.prestige += amount;
    }

    public int getRebirthPoints() {
        return rebirthPoints;
    }

    public void setRebirthPoints(int rebirthPoints) {
        this.rebirthPoints = rebirthPoints;
    }

    public void addRebirthPoints(int amount) {
        this.rebirthPoints += amount;
    }

    public Set<Integer> getCompletedRebirths() {
        return new HashSet<>(completedRebirths);
    }

    public boolean isRebirthCompleted(int rebirthNumber) {
        return completedRebirths.contains(rebirthNumber);
    }

    public void markRebirthCompleted(int rebirthNumber) {
        if (rebirthNumber >= 1 && rebirthNumber <= 5) {
            completedRebirths.add(rebirthNumber);
        }
    }

    public void setCompletedRebirths(Collection<Integer> rebirths) {
        completedRebirths.clear();
        for (Integer rebirth : rebirths) {
            if (rebirth != null && rebirth >= 1 && rebirth <= 5) {
                completedRebirths.add(rebirth);
            }
        }
    }

    public int getRebirthCores() {
        return rebirthCores;
    }

    public void setRebirthCores(int rebirthCores) {
        this.rebirthCores = Math.max(0, rebirthCores);
    }

    public int addRebirthCore() {
        this.rebirthCores = Math.min(5, this.rebirthCores + 1);
        return this.rebirthCores;
    }

    public Set<Integer> getFragmentRebirths() {
        return new HashSet<>(fragmentRebirths);
    }

    public boolean isFragmentRebirthGranted(int rebirthNumber) {
        return fragmentRebirths.contains(rebirthNumber);
    }

    public void markFragmentRebirth(int rebirthNumber) {
        if (rebirthNumber >= 1 && rebirthNumber <= 5) {
            fragmentRebirths.add(rebirthNumber);
        }
    }

    public void setFragmentRebirths(Collection<Integer> rebirths) {
        fragmentRebirths.clear();
        if (rebirths != null) {
            for (Integer rebirth : rebirths) {
                if (rebirth != null && rebirth >= 1 && rebirth <= 5) {
                    fragmentRebirths.add(rebirth);
                }
            }
        }
    }

    public Set<String> getDiscoveredPickaxes() {
        return new HashSet<>(discoveredPickaxes);
    }

    public boolean discoverPickaxe(String id) {
        return id != null && discoveredPickaxes.add(id);
    }

    public void setDiscoveredPickaxes(Collection<String> ids) {
        discoveredPickaxes.clear();
        if (ids != null) {
            for (String id : ids) {
                if (id != null && !id.isBlank()) {
                    discoveredPickaxes.add(id);
                }
            }
        }
    }

    public Set<String> getDiscoveredArmor() {
        return new HashSet<>(discoveredArmor);
    }

    public boolean discoverArmor(String id) {
        return id != null && discoveredArmor.add(id);
    }

    public void setDiscoveredArmor(Collection<String> ids) {
        discoveredArmor.clear();
        if (ids != null) {
            for (String id : ids) {
                if (id != null && !id.isBlank()) {
                    discoveredArmor.add(id);
                }
            }
        }
    }

    public Set<String> getDiscoveredPets() {
        return new HashSet<>(discoveredPets);
    }

    public boolean discoverPet(String id) {
        return id != null && discoveredPets.add(id);
    }

    public void setDiscoveredPets(Collection<String> ids) {
        discoveredPets.clear();
        if (ids != null) {
            for (String id : ids) {
                if (id != null && !id.isBlank()) {
                    discoveredPets.add(id);
                }
            }
        }
    }

    public int getPetLevel(String id) {
        return petLevels.getOrDefault(id, 1);
    }

    public void setPetLevel(String id, int level) {
        if (id != null && !id.isBlank()) {
            petLevels.put(id, Math.max(1, level));
        }
    }

    public Map<String, Integer> getPetLevels() {
        return new HashMap<>(petLevels);
    }

    public void setPetLevels(Map<String, Integer> values) {
        petLevels.clear();
        if (values != null) {
            values.forEach((id, level) -> {
                if (id != null && !id.isBlank() && level != null && level > 0) {
                    petLevels.put(id, level);
                }
            });
        }
    }

    public double getPetExperience(String id) {
        return petExperience.getOrDefault(id, 0.0);
    }

    public void setPetExperience(String id, double experience) {
        if (id != null && !id.isBlank()) {
            petExperience.put(id, Math.max(0.0, experience));
        }
    }

    public Map<String, Double> getPetExperiences() {
        return new HashMap<>(petExperience);
    }

    public void setPetExperiences(Map<String, Double> values) {
        petExperience.clear();
        if (values != null) {
            values.forEach((id, experience) -> {
                if (id != null && !id.isBlank() && experience != null && experience > 0) {
                    petExperience.put(id, experience);
                }
            });
        }
    }

    public double addPetExperience(String id, double amount) {
        if (id == null || id.isBlank() || amount <= 0) {
            return getPetExperience(id);
        }
        double value = getPetExperience(id) + amount;
        petExperience.put(id, value);
        return value;
    }

    public int getZentiumUpgrade(String id) {
        return zentiumUpgrades.getOrDefault(id, 0);
    }

    public void setZentiumUpgrade(String id, int rank) {
        if (id != null && !id.isBlank()) {
            zentiumUpgrades.put(id, Math.max(0, rank));
        }
    }

    public Map<String, Integer> getZentiumUpgrades() {
        return new HashMap<>(zentiumUpgrades);
    }

    public void setZentiumUpgrades(Map<String, Integer> values) {
        zentiumUpgrades.clear();
        if (values != null) {
            values.forEach((id, rank) -> {
                if (id != null && !id.isBlank() && rank != null && rank > 0) {
                    zentiumUpgrades.put(id, rank);
                }
            });
        }
    }

    public Set<Integer> getDiscoveredMines() {
        return new HashSet<>(discoveredMines);
    }

    public boolean discoverMine(int zone) {
        return zone > 0 && discoveredMines.add(zone);
    }

    public void setDiscoveredMines(Collection<Integer> zones) {
        discoveredMines.clear();
        if (zones != null) {
            for (Integer zone : zones) {
                if (zone != null && zone > 0 && zone <= 40) {
                    discoveredMines.add(zone);
                }
            }
        }
    }

    public Map<Integer, Integer> getMineMastery() {
        return new HashMap<>(mineMastery);
    }

    public int getMineBlocks(int zone) {
        return mineMastery.getOrDefault(zone, 0);
    }

    public int addMineBlocks(int zone, int amount) {
        if (zone <= 0 || zone > 40 || amount <= 0) {
            return getMineBlocks(zone);
        }
        int value = getMineBlocks(zone) + amount;
        mineMastery.put(zone, value);
        return value;
    }

    public void setMineMastery(Map<Integer, Integer> values) {
        mineMastery.clear();
        if (values != null) {
            values.forEach((zone, count) -> {
                if (zone != null && zone > 0 && zone <= 40 && count != null && count > 0) {
                    mineMastery.put(zone, count);
                }
            });
        }
    }

    public String getContractDate() {
        return contractDate;
    }

    public void setContractDate(String contractDate) {
        this.contractDate = contractDate == null ? "" : contractDate;
    }

    public List<ContractState> getDailyContracts() {
        return dailyContracts;
    }

    public void setDailyContracts(Collection<ContractState> contracts) {
        dailyContracts.clear();
        if (contracts != null) {
            for (ContractState contract : contracts) {
                if (contract != null && contract.getType() != null && !contract.getType().isBlank()) {
                    dailyContracts.add(contract);
                }
            }
        }
    }

    public boolean isContractBonusClaimed() {
        return contractBonusClaimed;
    }

    public void setContractBonusClaimed(boolean contractBonusClaimed) {
        this.contractBonusClaimed = contractBonusClaimed;
    }

    public boolean isDropMessagesEnabled() {
        return dropMessagesEnabled;
    }

    public void setDropMessagesEnabled(boolean dropMessagesEnabled) {
        this.dropMessagesEnabled = dropMessagesEnabled;
    }

    public boolean isLevelUpSoundEnabled() {
        return levelUpSoundEnabled;
    }

    public void setLevelUpSoundEnabled(boolean levelUpSoundEnabled) {
        this.levelUpSoundEnabled = levelUpSoundEnabled;
    }

    public String getPlayerMode() {
        return playerMode;
    }

    public void setPlayerMode(String playerMode) {
        this.playerMode = playerMode;
    }

    public Location getLastSafeLocation() {
        return lastSafeLocation;
    }

    public void setLastSafeLocation(Location lastSafeLocation) {
        this.lastSafeLocation = lastSafeLocation;
    }

    public boolean isInAFKZone() {
        return inAFKZone;
    }

    public void setInAFKZone(boolean inAFKZone) {
        this.inAFKZone = inAFKZone;
    }

    public long getAfkTime() {
        return afkTime;
    }

    public void setAfkTime(long afkTime) {
        this.afkTime = afkTime;
    }

    public void addAfkTime(long time) {
        this.afkTime += time;
    }

    public double getTotalMoneyEarned() {
        return totalMoneyEarned;
    }

    public void setTotalMoneyEarned(double amount) {
        this.totalMoneyEarned = amount;
    }

    public void addTotalMoneyEarned(double amount) {
        this.totalMoneyEarned += amount;
    }

    public double getLastKnownBalance() {
        return lastKnownBalance;
    }

    public void setLastKnownBalance(double balance) {
        this.lastKnownBalance = balance;
    }

    public double getTotalZentiumEarned() {
        return totalZentiumEarned;
    }

    public void setTotalZentiumEarned(double amount) {
        this.totalZentiumEarned = amount;
    }

    public void addTotalZentiumEarned(double amount) {
        this.totalZentiumEarned += amount;
    }

    public double getLastKnownZentium() {
        return lastKnownZentium;
    }

    public void setLastKnownZentium(double balance) {
        this.lastKnownZentium = balance;
    }

    // EXP Multiplier from rebirths
    public double getExpMultiplierBonus() {
        return expMultiplierBonus;
    }

    public void setExpMultiplierBonus(double expMultiplierBonus) {
        this.expMultiplierBonus = expMultiplierBonus;
    }

    public void addExpMultiplierBonus(double bonus) {
        this.expMultiplierBonus += bonus;
    }

    public double getTotalExpMultiplier() {
        return 1.0 + expMultiplierBonus;
    }

    public String getExpMultiplierDisplay() {
        int percent = (int) (expMultiplierBonus * 100);
        return "+" + percent + "%";
    }

    // Level up logic
    public boolean canLevelUp() {
        int maxLevel = 2100;
        try {
            maxLevel = skyxnetwork.miningTycoon.MiningTycoon.getInstance().getConfig().getInt("settings.max-level", 2100);
        } catch (Exception e) {
            // Use default
        }
        return experience >= experienceNeeded && level < maxLevel;
    }

    public void levelUp() {
        if (canLevelUp()) {
            experience -= experienceNeeded;
            level++;
            MiningTycoon plugin = MiningTycoon.getInstance();
            experienceNeeded = LevelCurve.experienceNeeded(plugin, level);
        }
    }

    // Reset for prestige
    public void resetForPrestige() {
        this.level = 1;
        this.experience = 0;
        this.experienceNeeded = LevelCurve.experienceNeeded(MiningTycoon.getInstance(), 1);
    }

    /**
     * One daily contract entry. The definition is frozen when the day starts,
     * so levelling up during the day cannot change the objective or reward.
     */
    public static class ContractState {
        private String type = "";
        private int target = 1;
        private int zone;
        private int progress;
        private double rewardCoins;
        private double rewardExp;
        private boolean claimed;
        private final Set<Integer> visitedZones = new HashSet<>();

        public ContractState() {
        }

        public ContractState(String type, int target, int zone, double rewardCoins, double rewardExp) {
            this.type = type == null ? "" : type;
            this.target = Math.max(1, target);
            this.zone = Math.max(0, Math.min(40, zone));
            this.rewardCoins = Math.max(0, rewardCoins);
            this.rewardExp = Math.max(0, rewardExp);
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type == null ? "" : type;
        }

        public int getTarget() {
            return target;
        }

        public void setTarget(int target) {
            this.target = Math.max(1, target);
        }

        public int getZone() {
            return zone;
        }

        public void setZone(int zone) {
            this.zone = Math.max(0, Math.min(40, zone));
        }

        public int getProgress() {
            return progress;
        }

        public void setProgress(int progress) {
            this.progress = Math.max(0, progress);
        }

        public double getRewardCoins() {
            return rewardCoins;
        }

        public void setRewardCoins(double rewardCoins) {
            this.rewardCoins = Math.max(0, rewardCoins);
        }

        public double getRewardExp() {
            return rewardExp;
        }

        public void setRewardExp(double rewardExp) {
            this.rewardExp = Math.max(0, rewardExp);
        }

        public boolean isClaimed() {
            return claimed;
        }

        public void setClaimed(boolean claimed) {
            this.claimed = claimed;
        }

        public Set<Integer> getVisitedZones() {
            return visitedZones;
        }

        public void setVisitedZones(Collection<Integer> zones) {
            visitedZones.clear();
            if (zones != null) {
                for (Integer zone : zones) {
                    if (zone != null && zone > 0 && zone <= 40) {
                        visitedZones.add(zone);
                    }
                }
            }
        }
    }
}