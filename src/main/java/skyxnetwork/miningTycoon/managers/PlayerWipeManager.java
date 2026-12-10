package skyxnetwork.miningTycoon.managers;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.LevelCurve;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Applies targeted resets to a player's MiningTycoon data. The command layer
 * owns confirmation and parsing; this class owns the actual stat mutations and
 * external balance calls.
 */
public class PlayerWipeManager {

    public enum Category {
        LEVEL("level"),
        EXP("exp"),
        MONEY("money"),
        ZENTIUM("zentium"),
        PRESTIGE("prestige"),
        REBIRTH("rebirth"),
        FORGE("forge"),
        FRAGMENTS("fragments"),
        COLLECTION("collection"),
        MINES("mines"),
        PICKAXES("pickaxes"),
        ARMOR("armor"),
        PETS("pets"),
        MASTERY("mastery"),
        CONTRACTS("contracts"),
        ZENTIUM_SHOP("zshop"),
        AFK("afk"),
        PLAYTIME("playtime");

        private final String key;

        Category(String key) {
            this.key = key;
        }

        public String key() {
            return key;
        }

        public static Category fromInput(String input) {
            String normalized = input.toLowerCase(Locale.ROOT).replace('_', '-');
            return switch (normalized) {
                case "level", "levels" -> LEVEL;
                case "exp", "experience", "xp" -> EXP;
                case "money", "coins", "balance" -> MONEY;
                case "zentium", "z" -> ZENTIUM;
                case "prestige" -> PRESTIGE;
                case "rebirth", "rebirths" -> REBIRTH;
                case "forge", "rebirth-forge", "rebirthforge", "rebirth-core", "cores" -> FORGE;
                case "fragment", "fragments", "shard", "shards" -> FRAGMENTS;
                case "collection", "collect" -> COLLECTION;
                case "mine", "mines" -> MINES;
                case "pickaxe", "pickaxes" -> PICKAXES;
                case "armor", "armors", "armour", "armours" -> ARMOR;
                case "pet", "pets" -> PETS;
                case "mastery", "masteries" -> MASTERY;
                case "contract", "contracts", "daily" -> CONTRACTS;
                case "zshop", "zentium-shop", "zentiumshop", "upgrades" -> ZENTIUM_SHOP;
                case "afk", "afktime", "afk-time" -> AFK;
                case "playtime", "play-time" -> PLAYTIME;
                default -> null;
            };
        }
    }

    public record WipeReport(Set<Category> applied, List<String> warnings) {
    }

    private final MiningTycoon plugin;

    public PlayerWipeManager(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public WipeReport wipe(OfflinePlayer target, PlayerData data, Set<Category> categories) {
        EnumSet<Category> applied = EnumSet.noneOf(Category.class);
        List<String> warnings = new ArrayList<>();

        Player online = target.isOnline() ? target.getPlayer() : null;

        if (categories.contains(Category.LEVEL)) {
            data.setLevel(1);
            data.setExperience(0);
            data.setExperienceNeeded(LevelCurve.experienceNeeded(plugin, 1));
            applied.add(Category.LEVEL);
        } else if (categories.contains(Category.EXP)) {
            data.setExperience(0);
            data.setExperienceNeeded(LevelCurve.experienceNeeded(plugin, data.getLevel()));
            applied.add(Category.EXP);
        }

        if (categories.contains(Category.MONEY)) {
            data.setTotalMoneyEarned(0);
            data.setLastKnownBalance(0);
            boolean success = online != null
                    ? plugin.getEconomyManager().setMoney(online, 0)
                    : plugin.getEconomyManager().setMoneyOffline(target, 0);
            if (!success && plugin.getEconomyManager().isEnabled()) {
                warnings.add("The external money balance could not be reset.");
            }
            applied.add(Category.MONEY);
        }

        if (categories.contains(Category.ZENTIUM)) {
            data.setTotalZentiumEarned(0);
            data.setLastKnownZentium(0);
            String name = target.getName() != null ? target.getName() : target.getUniqueId().toString();
            boolean success = Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                    "zentium set " + name + " 0");
            if (!success) {
                warnings.add("The external Zentium balance could not be reset.");
            }
            applied.add(Category.ZENTIUM);
        }

        if (categories.contains(Category.PRESTIGE)) {
            data.setPrestige(0);
            data.setExpMultiplierBonus(0);
            applied.add(Category.PRESTIGE);
        }

        if (categories.contains(Category.REBIRTH)) {
            data.setPrestige(0);
            data.setRebirthPoints(0);
            data.setCompletedRebirths(List.of());
            data.setExpMultiplierBonus(0);
            applied.add(Category.REBIRTH);
        }

        boolean wipeForge = categories.contains(Category.FORGE);
        boolean wipeFragments = categories.contains(Category.FRAGMENTS) || wipeForge;
        if (wipeForge) {
            data.setRebirthCores(0);
            applied.add(Category.FORGE);
        }
        if (wipeFragments) {
            data.setFragmentRebirths(List.of());
            if (online != null) {
                int fragments = plugin.getRebirthForgeManager().countFragments(online);
                if (fragments > 0) {
                    plugin.getRebirthForgeManager().removeFragments(online, fragments);
                }
            } else {
                warnings.add("Physical Rebirth Fragments can only be removed while the player is online.");
            }
            applied.add(Category.FRAGMENTS);
        }

        if (categories.contains(Category.COLLECTION)) {
            data.setDiscoveredPickaxes(List.of());
            data.setDiscoveredArmor(List.of());
            data.setDiscoveredPets(List.of());
            data.setDiscoveredMines(List.of());
            applied.add(Category.COLLECTION);
        } else {
            if (categories.contains(Category.PICKAXES)) {
                data.setDiscoveredPickaxes(List.of());
                applied.add(Category.PICKAXES);
            }
            if (categories.contains(Category.ARMOR)) {
                data.setDiscoveredArmor(List.of());
                applied.add(Category.ARMOR);
            }
            if (categories.contains(Category.PETS)) {
                data.setDiscoveredPets(List.of());
                applied.add(Category.PETS);
            }
            if (categories.contains(Category.MINES)) {
                data.setDiscoveredMines(List.of());
                applied.add(Category.MINES);
            }
        }

        if (categories.contains(Category.PETS)) {
            data.setPetLevels(Map.of());
            data.setPetExperiences(Map.of());
            applied.add(Category.PETS);
        }

        if (categories.contains(Category.MASTERY)) {
            data.setMineMastery(Map.of());
            applied.add(Category.MASTERY);
        }

        if (categories.contains(Category.CONTRACTS)) {
            data.setContractDate("");
            data.setDailyContracts(List.of());
            data.setContractBonusClaimed(false);
            applied.add(Category.CONTRACTS);
        }

        if (categories.contains(Category.ZENTIUM_SHOP)) {
            data.setZentiumUpgrades(Map.of());
            applied.add(Category.ZENTIUM_SHOP);
        }

        if (categories.contains(Category.AFK)) {
            data.setAfkTime(0);
            data.setInAFKZone(false);
            plugin.getAfkManager().setPlayerAfkTime(data.getUuid(), 0);
            applied.add(Category.AFK);
        }

        if (categories.contains(Category.PLAYTIME)) {
            resetPlaytimes(data.getUuid(), warnings);
            if (online != null) {
                online.setStatistic(Statistic.PLAY_ONE_MINUTE, 0);
                applied.add(Category.PLAYTIME);
            } else {
                warnings.add("Vanilla playtime can only be reset while the player is online.");
            }
        }

        plugin.getDataStorage().savePlayerData(data.getUuid(), data);
        plugin.getLeaderboardService().invalidateAll();
        plugin.getAfkManager().invalidateLeaderboardCache();

        if (online != null) {
            double progress = data.getExperience()
                    / Math.max(1.0, data.getExperienceNeeded());
            online.setLevel(data.getLevel());
            online.setExp((float) Math.max(0.0, Math.min(1.0, progress)));
        }

        return new WipeReport(applied, warnings);
    }

    /**
     * PlayTimes stores its own leaderboard and AFK values. Resetting only the
     * vanilla statistic makes its next quit calculation negative, so mirror the
     * reset into its data and in-memory AFK tracker when the plugin is present.
     */
    private void resetPlaytimes(java.util.UUID uuid, List<String> warnings) {
        try {
            Class<?> dataManagerClass = Class.forName("me.codedred.playtimes.data.DataManager");
            Object dataManager = dataManagerClass.getMethod("getInstance").invoke(null);
            boolean hasDatabase = (boolean) dataManagerClass.getMethod("hasDatabase")
                    .invoke(dataManager);
            if (hasDatabase) {
                warnings.add("PlayTimes uses a database; reset its playtime entry manually.");
            } else {
                FileConfiguration data = (FileConfiguration) dataManagerClass
                        .getMethod("getData").invoke(dataManager);
                data.set("leaderboard." + uuid, 0);
                data.set("afktime." + uuid, 0);
                dataManagerClass.getMethod("saveData").invoke(dataManager);
            }

            Class<?> afkClass = Class.forName("me.codedred.playtimes.afk.AFKManager");
            Object afkManager = afkClass.getMethod("getInstance").invoke(null);
            afkClass.getMethod("removePlayer", java.util.UUID.class)
                    .invoke(afkManager, uuid);
        } catch (ClassNotFoundException ignored) {
            // PlayTimes is optional.
        } catch (Throwable throwable) {
            warnings.add("PlayTimes data could not be reset automatically.");
        }
    }
}
