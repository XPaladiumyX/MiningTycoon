package skyxnetwork.miningTycoon.data;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.utils.LevelCurve;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * YAML player-data storage with atomic writes and a single background writer.
 *
 * <p>Player objects are only read on the server thread. A snapshot is taken before
 * handing work to the IO thread, so a slow disk never blocks the tick loop and a
 * crash during a write cannot leave a half-written player file.</p>
 */
public class DataStorage {

    private final MiningTycoon plugin;
    private final File dataFolder;
    private final ExecutorService ioExecutor;

    public DataStorage(MiningTycoon plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            plugin.getLogger().warning("Could not create playerdata directory: " + dataFolder);
        }
        this.ioExecutor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "MiningTycoon-Data-IO");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Synchronously saves a player. Used on quit and shutdown where the write must
     * be visible before the process exits.
     */
    public void savePlayerData(UUID uuid, PlayerData data) {
        write(uuid, snapshot(data));
    }

    /**
     * Queues a player snapshot on the background IO thread. Used on quit so a
     * 100-player disconnect wave does not block the server thread.
     */
    public void savePlayerDataAsync(UUID uuid, PlayerData data) {
        PlayerSnapshot snapshot = snapshot(data);
        try {
            ioExecutor.execute(() -> write(uuid, snapshot));
        } catch (RejectedExecutionException exception) {
            write(uuid, snapshot);
        }
    }

    /**
     * Saves every loaded player on the calling thread. Used on shutdown/reload.
     */
    public void saveAllData() {
        for (PlayerData data : new ArrayList<>(plugin.getPlayerDataManager().getAllPlayerData().values())) {
            write(data.getUuid(), snapshot(data));
        }
        plugin.getLogger().info("Saved all player data");
    }

    /**
     * Saves every loaded player on the background IO thread.
     */
    public void saveAllDataAsync() {
        List<PendingWrite> writes = new ArrayList<>();
        for (PlayerData data : new ArrayList<>(plugin.getPlayerDataManager().getAllPlayerData().values())) {
            writes.add(new PendingWrite(data.getUuid(), snapshot(data)));
        }
        if (writes.isEmpty()) {
            return;
        }
        ioExecutor.execute(() -> {
            for (PendingWrite write : writes) {
                write(write.uuid(), write.snapshot());
            }
        });
    }

    /**
     * Stops the IO thread after queued writes finish. Call before the final
     * synchronous save during shutdown.
     */
    public void shutdown() {
        ioExecutor.shutdown();
        try {
            if (!ioExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                plugin.getLogger().warning("Player-data IO thread did not finish within 5 seconds.");
                ioExecutor.shutdownNow();
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            ioExecutor.shutdownNow();
        }
    }

    public boolean hasPlayerData(UUID uuid) {
        return new File(dataFolder, uuid.toString() + ".yml").isFile();
    }

    public PlayerData loadPlayerData(UUID uuid) {
        File file = new File(dataFolder, uuid.toString() + ".yml");
        if (!file.exists()) {
            PlayerData fresh = new PlayerData(uuid);
            fresh.setExperienceNeeded(LevelCurve.experienceNeeded(plugin, fresh.getLevel()));
            return fresh;
        }

        FileConfiguration config;
        try {
            config = YamlConfiguration.loadConfiguration(file);
        } catch (RuntimeException exception) {
            quarantine(file, uuid);
            return new PlayerData(uuid);
        }
        PlayerData data = new PlayerData(uuid);

        data.setLevel(config.getInt("level", 1));
        data.setExperience(config.getDouble("experience", 0));
        data.setPrestige(config.getInt("prestige", 0));

        int dataVersion = config.getInt("data-version", 0);
        data.setDataVersion(dataVersion);
        double newRequirement = LevelCurve.experienceNeeded(plugin, data.getLevel());
        data.setExperienceNeeded(newRequirement);

        if (dataVersion < PlayerData.CURRENT_DATA_VERSION) {
            // Pre-2.1.3 data used the old exponential curve. Its stored EXP
            // can be billions of times above the new requirement, so do not
            // let returning players jump straight to the level cap.
            backupBeforeMigration(file, uuid, dataVersion);
            if (data.getExperience() > newRequirement * 1.5) {
                data.setExperience(0);
            }
            data.setDataVersion(PlayerData.CURRENT_DATA_VERSION);
            plugin.getLogger().info("Migrated player data " + uuid + " from version "
                    + dataVersion + " to " + PlayerData.CURRENT_DATA_VERSION);
        }
        data.setRebirthPoints(config.getInt("rebirthPoints", 0));
        data.setRebirthCores(config.getInt("rebirth-cores", 0));
        data.setFragmentRebirths(config.getIntegerList("rebirth-fragments.granted"));

        if (config.contains("completedRebirths")) {
            data.setCompletedRebirths(config.getIntegerList("completedRebirths"));
        } else {
            // Migration from pre-2.2 data: infer completed portals from the
            // prestige counter so existing players are not blocked or farmed.
            data.setCompletedRebirths(inferCompletedRebirths(data.getPrestige()));
        }
        data.setDiscoveredPickaxes(config.getStringList("collection.pickaxes"));
        data.setDiscoveredArmor(config.getStringList("collection.armor"));
        data.setDiscoveredPets(config.getStringList("collection.pets"));
        Map<String, Integer> petLevels = new java.util.HashMap<>();
        org.bukkit.configuration.ConfigurationSection petLevelSection =
                config.getConfigurationSection("pets.levels");
        if (petLevelSection != null) {
            for (String key : petLevelSection.getKeys(false)) {
                petLevels.put(key, Math.max(1, petLevelSection.getInt(key, 1)));
            }
        }
        data.setPetLevels(petLevels);
        Map<String, Double> petExperience = new java.util.HashMap<>();
        org.bukkit.configuration.ConfigurationSection petExpSection =
                config.getConfigurationSection("pets.experience");
        if (petExpSection != null) {
            for (String key : petExpSection.getKeys(false)) {
                petExperience.put(key, Math.max(0.0, petExpSection.getDouble(key, 0.0)));
            }
        }
        data.setPetExperiences(petExperience);
        Map<String, Integer> zentiumUpgrades = new java.util.HashMap<>();
        org.bukkit.configuration.ConfigurationSection zentiumSection =
                config.getConfigurationSection("zentium-upgrades");
        if (zentiumSection != null) {
            for (String key : zentiumSection.getKeys(false)) {
                zentiumUpgrades.put(key, Math.max(0, zentiumSection.getInt(key, 0)));
            }
        }
        data.setZentiumUpgrades(zentiumUpgrades);
        data.setDiscoveredMines(config.getIntegerList("collection.mines"));
        Map<Integer, Integer> mastery = new java.util.HashMap<>();
        org.bukkit.configuration.ConfigurationSection masterySection =
                config.getConfigurationSection("mastery.mines");
        if (masterySection != null) {
            for (String key : masterySection.getKeys(false)) {
                try {
                    int zone = Integer.parseInt(key);
                    mastery.put(zone, masterySection.getInt(key));
                } catch (NumberFormatException ignored) {
                    // Ignore malformed mastery keys.
                }
            }
        }
        data.setMineMastery(mastery);
        data.setContractDate(config.getString("contracts.date", ""));
        List<PlayerData.ContractState> contracts = new ArrayList<>();
        for (Map<?, ?> entry : config.getMapList("contracts.entries")) {
            PlayerData.ContractState contract = new PlayerData.ContractState();
            contract.setType(asString(entry.get("type")));
            contract.setTarget(asInt(entry.get("target"), 1));
            contract.setZone(asInt(entry.get("zone"), 0));
            contract.setProgress(asInt(entry.get("progress"), 0));
            contract.setRewardCoins(asDouble(entry.get("reward-coins"), 0));
            contract.setRewardExp(asDouble(entry.get("reward-exp"), 0));
            contract.setClaimed(Boolean.parseBoolean(asString(entry.get("claimed"))));
            List<Integer> visited = new ArrayList<>();
            Object rawVisited = entry.get("visited");
            if (rawVisited instanceof List<?> list) {
                for (Object value : list) {
                    visited.add(asInt(value, 0));
                }
            }
            contract.setVisitedZones(visited);
            if (!contract.getType().isBlank()) {
                contracts.add(contract);
            }
        }
        data.setDailyContracts(contracts);
        data.setContractBonusClaimed(config.getBoolean("contracts.bonus-claimed", false));
        data.setExpMultiplierBonus(config.getDouble("expMultiplierBonus", 0.0));
        data.setDropMessagesEnabled(config.getBoolean("dropMessagesEnabled", true));
        data.setLevelUpSoundEnabled(config.getBoolean("levelUpSoundEnabled", true));
        data.setPlayerMode(config.getString("playerMode", "player"));
        data.setAfkTime(config.getLong("afkTime", 0));
        data.setTotalMoneyEarned(config.getDouble("totalMoneyEarned", 0));
        data.setLastKnownBalance(config.getDouble("lastKnownBalance", 0));
        data.setTotalZentiumEarned(config.getDouble("totalZentiumEarned", 0));
        data.setLastKnownZentium(config.getDouble("lastKnownZentium", 0));

        return data;
    }

    public void loadAllData() {
        // Data is loaded on player join.
        plugin.getLogger().info("Player data will be loaded on join");
    }

    public void loadAllSavedPlayerData() {
        int count = 0;
        File[] files = dataFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;

        for (File file : files) {
            try {
                String uuidStr = file.getName().replace(".yml", "");
                UUID uuid = UUID.fromString(uuidStr);
                if (!plugin.getPlayerDataManager().getAllPlayerData().containsKey(uuid)) {
                    PlayerData data = loadPlayerData(uuid);
                    plugin.getPlayerDataManager().getAllPlayerData().put(uuid, data);
                    count++;
                }
            } catch (IllegalArgumentException e) {
                // Invalid UUID file name.
            }
        }
        plugin.getLogger().info("Preloaded " + count + " offline player data files for leaderboards");
    }

    private void backupBeforeMigration(File file, UUID uuid, int oldVersion) {
        File backup = new File(dataFolder, uuid + ".yml.pre-v" + oldVersion + ".bak");
        if (backup.exists()) {
            return;
        }
        try {
            Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.COPY_ATTRIBUTES);
        } catch (IOException exception) {
            plugin.getLogger().warning("Could not back up player data before migration for " + uuid);
        }
    }

    private void quarantine(File file, UUID uuid) {
        File broken = new File(dataFolder, uuid + ".yml.corrupt-" + System.currentTimeMillis());
        try {
            Files.move(file.toPath(), broken.toPath(), StandardCopyOption.REPLACE_EXISTING);
            plugin.getLogger().severe("Corrupt player data quarantined: " + broken.getName());
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not quarantine corrupt player data for " + uuid);
        }
    }

    private PlayerSnapshot snapshot(PlayerData data) {
        return new PlayerSnapshot(
                data.getLevel(),
                data.getExperience(),
                data.getExperienceNeeded(),
                data.getPrestige(),
                data.getRebirthPoints(),
                data.getExpMultiplierBonus(),
                data.isDropMessagesEnabled(),
                data.isLevelUpSoundEnabled(),
                data.getPlayerMode(),
                data.getAfkTime(),
                data.getTotalMoneyEarned(),
                data.getLastKnownBalance(),
                data.getTotalZentiumEarned(),
                data.getLastKnownZentium(),
                data.getCompletedRebirths().stream().sorted().toList(),
                data.getFragmentRebirths().stream().sorted().toList(),
                data.getRebirthCores(),
                data.getDiscoveredPickaxes().stream().sorted().toList(),
                data.getDiscoveredArmor().stream().sorted().toList(),
                data.getDiscoveredPets().stream().sorted().toList(),
                new java.util.HashMap<>(data.getPetLevels()),
                new java.util.HashMap<>(data.getPetExperiences()),
                new java.util.HashMap<>(data.getZentiumUpgrades()),
                data.getDiscoveredMines().stream().sorted().toList(),
                new java.util.HashMap<>(data.getMineMastery()),
                data.getContractDate(),
                data.getDailyContracts().stream().map(contract -> new ContractSnapshot(
                        contract.getType(),
                        contract.getTarget(),
                        contract.getZone(),
                        contract.getProgress(),
                        contract.getRewardCoins(),
                        contract.getRewardExp(),
                        contract.isClaimed(),
                        new ArrayList<>(contract.getVisitedZones().stream().sorted().toList())
                )).toList(),
                data.isContractBonusClaimed(),
                data.getDataVersion()
        );
    }

    private void write(UUID uuid, PlayerSnapshot snapshot) {
        File file = new File(dataFolder, uuid.toString() + ".yml");
        File temporary = new File(dataFolder, uuid.toString() + ".yml.tmp");

        // Load first so unknown/custom keys written by older versions are preserved.
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        config.set("level", snapshot.level());
        config.set("experience", snapshot.experience());
        config.set("experienceNeeded", snapshot.experienceNeeded());
        config.set("prestige", snapshot.prestige());
        config.set("rebirthPoints", snapshot.rebirthPoints());
        config.set("expMultiplierBonus", snapshot.expMultiplierBonus());
        config.set("dropMessagesEnabled", snapshot.dropMessagesEnabled());
        config.set("levelUpSoundEnabled", snapshot.levelUpSoundEnabled());
        config.set("playerMode", snapshot.playerMode());
        config.set("afkTime", snapshot.afkTime());
        config.set("totalMoneyEarned", snapshot.totalMoneyEarned());
        config.set("lastKnownBalance", snapshot.lastKnownBalance());
        config.set("totalZentiumEarned", snapshot.totalZentiumEarned());
        config.set("lastKnownZentium", snapshot.lastKnownZentium());
        config.set("completedRebirths", snapshot.completedRebirths());
        config.set("rebirth-fragments.granted", snapshot.fragmentRebirths());
        config.set("rebirth-cores", snapshot.rebirthCores());
        config.set("collection.pickaxes", snapshot.discoveredPickaxes());
        config.set("collection.armor", snapshot.discoveredArmor());
        config.set("collection.pets", snapshot.discoveredPets());
        config.set("pets.levels", snapshot.petLevels());
        config.set("pets.experience", snapshot.petExperience());
        config.set("zentium-upgrades", snapshot.zentiumUpgrades());
        config.set("collection.mines", snapshot.discoveredMines());
        config.set("mastery.mines", snapshot.mineMastery());
        config.set("contracts.date", snapshot.contractDate());
        List<Map<String, Object>> contractEntries = new ArrayList<>();
        for (ContractSnapshot contract : snapshot.contracts()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("type", contract.type());
            entry.put("target", contract.target());
            entry.put("zone", contract.zone());
            entry.put("progress", contract.progress());
            entry.put("reward-coins", contract.rewardCoins());
            entry.put("reward-exp", contract.rewardExp());
            entry.put("claimed", contract.claimed());
            entry.put("visited", contract.visitedZones());
            contractEntries.add(entry);
        }
        config.set("contracts.entries", contractEntries);
        config.set("contracts.bonus-claimed", snapshot.contractBonusClaimed());
        config.set("data-version", snapshot.dataVersion());

        try {
            config.save(temporary);
            moveAtomically(temporary.toPath(), file.toPath());
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save player data for " + uuid + ": " + exception.getMessage());
            temporary.delete();
        }
    }

    private void moveAtomically(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException unsupported) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private String asString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private int asInt(Object value, int fallback) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private double asDouble(Object value, double fallback) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private List<Integer> inferCompletedRebirths(int prestige) {
        List<Integer> result = new ArrayList<>();
        if (prestige >= 1) result.add(1);
        if (prestige >= 3) result.add(2);
        if (prestige >= 6) result.add(3);
        if (prestige >= 10) result.add(4);
        if (prestige >= 15) result.add(5);
        return result;
    }

    private record PendingWrite(UUID uuid, PlayerSnapshot snapshot) {
    }

    private record PlayerSnapshot(
            int level,
            double experience,
            double experienceNeeded,
            int prestige,
            int rebirthPoints,
            double expMultiplierBonus,
            boolean dropMessagesEnabled,
            boolean levelUpSoundEnabled,
            String playerMode,
            long afkTime,
            double totalMoneyEarned,
            double lastKnownBalance,
            double totalZentiumEarned,
            double lastKnownZentium,
            List<Integer> completedRebirths,
            List<Integer> fragmentRebirths,
            int rebirthCores,
            List<String> discoveredPickaxes,
            List<String> discoveredArmor,
            List<String> discoveredPets,
            Map<String, Integer> petLevels,
            Map<String, Double> petExperience,
            Map<String, Integer> zentiumUpgrades,
            List<Integer> discoveredMines,
            Map<Integer, Integer> mineMastery,
            String contractDate,
            List<ContractSnapshot> contracts,
            boolean contractBonusClaimed,
            int dataVersion
    ) {
    }

    private record ContractSnapshot(
            String type,
            int target,
            int zone,
            int progress,
            double rewardCoins,
            double rewardExp,
            boolean claimed,
            List<Integer> visitedZones
    ) {
    }
}
