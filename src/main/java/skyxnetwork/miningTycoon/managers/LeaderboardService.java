package skyxnetwork.miningTycoon.managers;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Shared leaderboard source for the Java GUI, Bedrock forms and commands.
 */
public class LeaderboardService {

    public enum Type {
        LEVEL("level", "Levels", Material.EXPERIENCE_BOTTLE),
        PRESTIGE("prestige", "Prestige", Material.NETHER_STAR),
        REBIRTH("rebirth", "Rebirth Points", Material.ECHO_SHARD),
        AFK("afk", "AFK Time", Material.CLOCK),
        MONEY_EARNED("money", "Money Earned", Material.GOLD_INGOT),
        BALANCE("balance", "Balance", Material.EMERALD),
        ZENTIUM_EARNED("zentium", "Zentium Earned", Material.AMETHYST_SHARD),
        ZENTIUM_BALANCE("zentium_balance", "Zentium Balance", Material.AMETHYST_CLUSTER);

        private final String key;
        private final String label;
        private final Material icon;

        Type(String key, String label, Material icon) {
            this.key = key;
            this.label = label;
            this.icon = icon;
        }

        public String key() {
            return key;
        }

        public String label() {
            return label;
        }

        public Material icon() {
            return icon;
        }

        public static Type fromKey(String key) {
            if (key == null) {
                return LEVEL;
            }
            for (Type type : values()) {
                if (type.key.equalsIgnoreCase(key) || type.name().equalsIgnoreCase(key)) {
                    return type;
                }
            }
            return LEVEL;
        }
    }

    private final MiningTycoon plugin;

    public LeaderboardService(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public List<Entry> top(Type type, int limit) {
        if (type == Type.AFK) {
            return topAfk(limit);
        }
        List<PlayerData> data = new ArrayList<>(plugin.getPlayerDataManager().getAllPlayerData().values());
        data.sort(comparator(type));
        List<Entry> result = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, data.size()); i++) {
            PlayerData entry = data.get(i);
            result.add(new Entry(entry.getUuid(), name(entry.getUuid()),
                    value(type, entry)));
        }
        return result;
    }

    private List<Entry> topAfk(int limit) {
        List<Entry> result = new ArrayList<>();
        for (var afk : plugin.getAfkManager().getTopAfkPlayers(limit)) {
            UUID uuid = afk.getKey();
            result.add(new Entry(uuid, name(uuid),
                    plugin.getAfkManager().getDetailedAfkTime(uuid)));
        }
        return result;
    }

    private Comparator<PlayerData> comparator(Type type) {
        return switch (type) {
            case LEVEL -> Comparator.comparingInt(PlayerData::getLevel).reversed();
            case PRESTIGE -> Comparator.comparingInt(PlayerData::getPrestige).reversed();
            case REBIRTH -> Comparator.comparingInt(PlayerData::getRebirthPoints).reversed();
            case MONEY_EARNED -> Comparator.comparingDouble(PlayerData::getTotalMoneyEarned).reversed();
            case BALANCE -> Comparator.comparingDouble(PlayerData::getLastKnownBalance).reversed();
            case ZENTIUM_EARNED -> Comparator.comparingDouble(PlayerData::getTotalZentiumEarned).reversed();
            case ZENTIUM_BALANCE -> Comparator.comparingDouble(PlayerData::getLastKnownZentium).reversed();
            default -> Comparator.comparingInt(PlayerData::getLevel).reversed();
        };
    }

    public int rank(Type type, UUID uuid) {
        if (type == Type.AFK) {
            return plugin.getAfkManager().getPlayerRank(uuid);
        }
        List<PlayerData> data = new ArrayList<>(plugin.getPlayerDataManager().getAllPlayerData().values());
        data.sort(comparator(type));
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getUuid().equals(uuid)) {
                return i + 1;
            }
        }
        return -1;
    }

    public String value(Type type, PlayerData data) {
        return switch (type) {
            case LEVEL -> "Lv " + data.getLevel();
            case PRESTIGE -> data.getPrestige() + " Prestige";
            case REBIRTH -> data.getRebirthPoints() + " points";
            case AFK -> plugin.getAfkManager().getDetailedAfkTime(data.getUuid());
            case MONEY_EARNED -> NumberFormatter.format(data.getTotalMoneyEarned()) + " coins";
            case BALANCE -> NumberFormatter.format(data.getLastKnownBalance()) + " coins";
            case ZENTIUM_EARNED -> NumberFormatter.format(data.getTotalZentiumEarned()) + " Zentium";
            case ZENTIUM_BALANCE -> NumberFormatter.format(data.getLastKnownZentium()) + " Zentium";
        };
    }

    public String name(UUID uuid) {
        OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
        String name = offline.getName();
        if (name == null || name.isBlank()) {
            name = plugin.getAfkManager().getPlayerName(uuid);
        }
        return name == null || name.isBlank() ? "Unknown" : name;
    }

    public record Entry(UUID uuid, String name, String value) {
    }
}
