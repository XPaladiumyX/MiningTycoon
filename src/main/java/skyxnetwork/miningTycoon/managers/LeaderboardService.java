package skyxnetwork.miningTycoon.managers;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Shared leaderboard source for the Java GUI and Bedrock forms.
 */
public class LeaderboardService {

    public enum Type {
        LEVEL("level", "Levels", Material.EXPERIENCE_BOTTLE),
        PRESTIGE("prestige", "Prestige", Material.NETHER_STAR),
        REBIRTH("rebirth", "Rebirth Points", Material.ECHO_SHARD),
        AFK("afk", "AFK Time", Material.CLOCK),
        PLAYTIME("playtime", "Playtime", Material.CLOCK),
        MONEY_EARNED("money", "Money Earned", Material.GOLD_INGOT),
        BALANCE("balance", "Balance", Material.EMERALD),
        ZENTIUM("zentium", "Zentium", Material.AMETHYST_SHARD);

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

    private static final long DEFAULT_CACHE_TTL_MS = 5000L;

    private final MiningTycoon plugin;
    private final Map<Type, CachedData> cache = new EnumMap<>(Type.class);
    private final Object cacheLock = new Object();
    private long cacheTtlMs;

    private record CachedData(List<PlayerData> entries, long cachedAt) {
    }

    public LeaderboardService(MiningTycoon plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        cacheTtlMs = Math.max(0L, plugin.getConfig()
                .getLong("settings.leaderboard-cache-seconds", 5L) * 1000L);
        invalidateAll();
    }

    public void invalidateAll() {
        synchronized (cacheLock) {
            cache.clear();
        }
    }

    public List<Entry> top(Type type, int limit) {
        if (type == Type.AFK) {
            return topAfk(limit);
        }
        List<PlayerData> data = playerSnapshot(type);
        List<Entry> result = new ArrayList<>();
        int size = Math.min(Math.max(0, limit), data.size());
        for (int i = 0; i < size; i++) {
            PlayerData entry = data.get(i);
            result.add(new Entry(entry.getUuid(), name(entry.getUuid()), value(type, entry)));
        }
        return result;
    }

    /**
     * Cached player-data snapshot used by the built-in placeholders. AFK
     * rankings are handled separately by {@link #top(Type, int)}.
     */
    public List<PlayerData> topData(Type type, int limit) {
        if (type == Type.AFK) {
            return List.of();
        }
        List<PlayerData> data = playerSnapshot(type);
        int size = Math.min(Math.max(0, limit), data.size());
        return List.copyOf(data.subList(0, size));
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

    private List<PlayerData> playerSnapshot(Type type) {
        if (cacheTtlMs <= 0) {
            return buildPlayerData(type);
        }

        long now = System.currentTimeMillis();
        synchronized (cacheLock) {
            CachedData cached = cache.get(type);
            if (cached != null && now - cached.cachedAt() <= cacheTtlMs) {
                return cached.entries();
            }

            List<PlayerData> snapshot = List.copyOf(buildPlayerData(type));
            cache.put(type, new CachedData(snapshot, now));
            return snapshot;
        }
    }

    private List<PlayerData> buildPlayerData(Type type) {
        List<PlayerData> data = new ArrayList<>(
                plugin.getPlayerDataManager().getAllPlayerData().values());
        if (type == Type.ZENTIUM) {
            data.sort((a, b) -> Double.compare(zentiumBalance(b), zentiumBalance(a)));
        } else if (type == Type.PLAYTIME) {
            data.sort(Comparator.comparingLong(this::playtimeTicks).reversed());
        } else {
            data.sort(comparator(type));
        }
        return data;
    }

    private Comparator<PlayerData> comparator(Type type) {
        return switch (type) {
            case LEVEL -> Comparator.comparingInt(PlayerData::getLevel).reversed();
            case PRESTIGE -> Comparator.comparingInt(PlayerData::getPrestige).reversed();
            case REBIRTH -> Comparator.comparingInt(PlayerData::getRebirthPoints).reversed();
            case MONEY_EARNED -> Comparator.comparingDouble(PlayerData::getTotalMoneyEarned).reversed();
            case BALANCE -> Comparator.comparingDouble(PlayerData::getLastKnownBalance).reversed();
            case ZENTIUM -> Comparator.comparingDouble(this::zentiumBalance).reversed();
            default -> Comparator.comparingInt(PlayerData::getLevel).reversed();
        };
    }

    public int rank(Type type, UUID uuid) {
        if (type == Type.AFK) {
            return plugin.getAfkManager().getPlayerRank(uuid);
        }
        List<PlayerData> data = playerSnapshot(type);
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getUuid().equals(uuid)) {
                return i + 1;
            }
        }
        return -1;
    }

    public String playtime(UUID uuid) {
        try {
            return formatTicks(Bukkit.getOfflinePlayer(uuid)
                    .getStatistic(Statistic.PLAY_ONE_MINUTE));
        } catch (Exception ignored) {
            return "0m";
        }
    }

    public String value(Type type, PlayerData data) {
        return switch (type) {
            case LEVEL -> "Lv " + data.getLevel();
            case PRESTIGE -> data.getPrestige() + " Prestige";
            case REBIRTH -> data.getRebirthPoints() + " points";
            case AFK -> plugin.getAfkManager().getDetailedAfkTime(data.getUuid());
            case PLAYTIME -> formatTicks(playtimeTicks(data));
            case MONEY_EARNED -> NumberFormatter.format(data.getTotalMoneyEarned()) + " coins";
            case BALANCE -> NumberFormatter.format(data.getLastKnownBalance()) + " coins";
            case ZENTIUM -> NumberFormatter.format(zentiumBalance(data)) + " Zentium";
        };
    }

    private long playtimeTicks(PlayerData data) {
        try {
            return Bukkit.getOfflinePlayer(data.getUuid()).getStatistic(Statistic.PLAY_ONE_MINUTE);
        } catch (Exception ignored) {
            return 0;
        }
    }

    private String formatTicks(long ticks) {
        long seconds = ticks / 20;
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        if (days > 0) return days + "d " + hours + "h";
        if (hours > 0) return hours + "h " + minutes + "m";
        return minutes + "m";
    }

    /**
     * Uses the live ExcellentEconomy balance for online players and the last
     * saved balance for offline players.
     */
    public double zentiumBalance(PlayerData data) {
        Player player = Bukkit.getPlayer(data.getUuid());
        if (player != null && player.isOnline()
                && Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            try {
                String raw = PlaceholderAPI.setPlaceholders(player,
                        "%excellenteconomy_balance_raw_zentium%");
                if (raw != null && !raw.isBlank() && !raw.contains("%")) {
                    return Double.parseDouble(raw.replaceAll("[^0-9.]", ""));
                }
            } catch (Exception ignored) {
                // Fall back to the saved balance.
            }
        }
        return data.getLastKnownZentium();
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
