package skyxnetwork.miningTycoon.managers;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class WorldGuardManager {

    private static final long DEFAULT_CACHE_TTL_MS = 5000L;
    private static final int CACHE_CLEANUP_THRESHOLD = 20000;

    private final MiningTycoon plugin;
    private final Map<RegionKey, CachedRegions> regionCache = new ConcurrentHashMap<>();
    private final AtomicLong lastCleanupAt = new AtomicLong();
    private final long cacheTtlMs;
    private boolean worldGuardEnabled = false;

    public WorldGuardManager(MiningTycoon plugin) {
        this.plugin = plugin;
        this.cacheTtlMs = Math.max(0L, plugin.getConfig()
                .getLong("settings.worldguard-cache-ms", DEFAULT_CACHE_TTL_MS));

        try {
            Class.forName("com.sk89q.worldguard.WorldGuard");
            worldGuardEnabled = true;
            plugin.getLogger().info("WorldGuard integration enabled!");
        } catch (ClassNotFoundException e) {
            plugin.getLogger().warning("WorldGuard not found! Zone restrictions will use fallback system.");
        }
    }

    public List<String> getRegionsAtLocation(Location location) {
        if (!worldGuardEnabled || location == null || location.getWorld() == null) {
            return List.of();
        }

        RegionKey key = new RegionKey(location.getWorld().getUID(),
                location.getBlockX(), location.getBlockY(), location.getBlockZ());
        long now = System.currentTimeMillis();

        if (cacheTtlMs > 0) {
            CachedRegions cached = regionCache.get(key);
            if (cached != null && now - cached.cachedAt() <= cacheTtlMs) {
                return cached.regions();
            }
        }

        try {
            RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
            RegionQuery query = container.createQuery();
            ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt(location));

            List<String> regionNames = new ArrayList<>();
            for (ProtectedRegion region : set) {
                regionNames.add(region.getId());
            }
            List<String> result = List.copyOf(regionNames);
            if (cacheTtlMs > 0) {
                regionCache.put(key, new CachedRegions(result, now));
                cleanupExpired(now);
            }
            return result;
        } catch (Exception e) {
            plugin.getLogger().warning("Error getting regions at location: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Clears cached WorldGuard lookups after region changes or a plugin reload.
     */
    public void invalidateCache() {
        regionCache.clear();
    }

    public int getCacheSize() {
        return regionCache.size();
    }

    private void cleanupExpired(long now) {
        if (regionCache.size() < CACHE_CLEANUP_THRESHOLD) {
            return;
        }
        long last = lastCleanupAt.get();
        if (now - last < 1000 || !lastCleanupAt.compareAndSet(last, now)) {
            return;
        }
        regionCache.entrySet().removeIf(entry ->
                now - entry.getValue().cachedAt() > cacheTtlMs);
    }

    private record RegionKey(java.util.UUID worldId, int x, int y, int z) {
    }

    private record CachedRegions(List<String> regions, long cachedAt) {
    }

    public boolean isInRegion(Player player, String regionName) {
        if (!worldGuardEnabled) {
            return false;
        }

        return getRegionsAtLocation(player.getLocation()).contains(regionName);
    }

    public boolean isWorldGuardEnabled() {
        return worldGuardEnabled;
    }

    // Get zone number from region name
    public Integer getZoneNumberFromRegions(List<String> regions) {
        for (String region : regions) {
            if (region.startsWith("zone_")) {
                try {
                    return Integer.parseInt(region.substring(5));
                } catch (NumberFormatException e) {
                    // Ignore invalid zone names
                }
            }
        }
        return null;
    }

    public boolean regionExists(String regionName) {
        if (!worldGuardEnabled) {
            return false;
        }

        try {
            String worldName = plugin.getConfig().getString("settings.world-name", "mining_tycoon");
            World world = plugin.getServer().getWorld(worldName);
            if (world == null) return false;

            RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
            RegionQuery query = container.createQuery();
            Location testLoc = new Location(world, 0, 64, 0);
            ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt(testLoc));
            
            for (ProtectedRegion region : set) {
                if (region.getId().equalsIgnoreCase(regionName)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public Set<String> getAllRegionNames() {
        if (!worldGuardEnabled) {
            return java.util.Collections.emptySet();
        }

        try {
            String worldName = plugin.getConfig().getString("settings.world-name", "mining_tycoon");
            World world = plugin.getServer().getWorld(worldName);
            if (world == null) return java.util.Collections.emptySet();

            RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
            RegionQuery query = container.createQuery();
            
            // Test center of each potential zone (just test 40 positions)
            java.util.Set<String> regionNames = new java.util.HashSet<>();
            for (int i = 1; i <= 80; i++) {
                // Common zone coordinates - adjust as need
                int baseX = (i - 1) * 20;
                Location loc = new Location(world, baseX, 64, 0);
                ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt(loc));
                for (ProtectedRegion region : set) {
                    regionNames.add(region.getId());
                }
            }
            
            return regionNames;
        } catch (Exception e) {
            return java.util.Collections.emptySet();
        }
    }
    
    // Simple check - just return true if WG is enabled
    public boolean hasAnyRegion() {
        return worldGuardEnabled;
    }
}
