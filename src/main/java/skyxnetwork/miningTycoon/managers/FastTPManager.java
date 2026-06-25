package skyxnetwork.miningTycoon.managers;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import skyxnetwork.miningTycoon.MiningTycoon;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class FastTPManager {

    private final MiningTycoon plugin;
    private final Map<Integer, ZoneEntry> zones;
    private final File locationsFile;

    public FastTPManager(MiningTycoon plugin) {
        this.plugin = plugin;
        this.zones = new HashMap<>();
        this.locationsFile = new File(plugin.getDataFolder(), "fasttp_locations.yml");
        loadLocations();
    }

    public void loadLocations() {
        zones.clear();

        if (!locationsFile.exists()) {
            plugin.saveResource("fasttp_locations.yml", false);
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(locationsFile);
        org.bukkit.World world = Bukkit.getWorld("mining_tycoon");
        if (world == null) world = Bukkit.getWorlds().get(0);
        if (world == null) return;

        int loaded = 0;
        for (String key : config.getKeys(false)) {
            try {
                int zone = Integer.parseInt(key);
                double x = config.getDouble(key + ".x");
                double y = config.getDouble(key + ".y");
                double z = config.getDouble(key + ".z");
                float yaw = (float) config.getDouble(key + ".yaw", 0);
                float pitch = (float) config.getDouble(key + ".pitch", 0);

                String blockName = config.getString(key + ".block", "BARRIER");
                Material block = Material.getMaterial(blockName);
                if (block == null) block = Material.BARRIER;

                int money = config.getInt(key + ".money", 0);
                int exp = config.getInt(key + ".exp", 0);

                Location loc = new Location(world, x, y, z, yaw, pitch);
                zones.put(zone, new ZoneEntry(loc, block, money, exp));
                loaded++;
            } catch (NumberFormatException e) {
                plugin.getLogger().warning("Invalid zone key in fasttp_locations.yml: " + key);
            }
        }

        plugin.getLogger().info("Loaded " + loaded + " fasttp locations with display config");
    }

    public void setLocation(int zone, Location loc) {
        ZoneEntry existing = zones.get(zone);
        if (existing != null) {
            zones.put(zone, new ZoneEntry(loc.clone(), existing.block, existing.money, existing.exp));
        } else {
            zones.put(zone, new ZoneEntry(loc.clone(), Material.BARRIER, 0, 0));
        }
        saveLocations();
    }

    public void setConfig(int zone, Material block, int money, int exp) {
        ZoneEntry existing = zones.get(zone);
        if (existing != null) {
            zones.put(zone, new ZoneEntry(existing.location, block, money, exp));
        } else {
            org.bukkit.World world = Bukkit.getWorld("mining_tycoon");
            if (world == null) world = Bukkit.getWorlds().get(0);
            if (world == null) return;
            zones.put(zone, new ZoneEntry(new Location(world, 0, 64, 0), block, money, exp));
        }
        saveLocations();
    }

    public Location getLocation(int zone) {
        ZoneEntry entry = zones.get(zone);
        return entry != null ? entry.location : null;
    }

    public ZoneEntry getZoneEntry(int zone) {
        return zones.get(zone);
    }

    public Map<Integer, ZoneEntry> getAllZones() {
        return new HashMap<>(zones);
    }

    public boolean hasLocation(int zone) {
        ZoneEntry entry = zones.get(zone);
        return entry != null && entry.location != null;
    }

    public void saveLocations() {
        FileConfiguration config = new YamlConfiguration();
        for (Map.Entry<Integer, ZoneEntry> entry : zones.entrySet()) {
            String key = entry.getKey().toString();
            ZoneEntry ze = entry.getValue();
            config.set(key + ".x", ze.location.getX());
            config.set(key + ".y", ze.location.getY());
            config.set(key + ".z", ze.location.getZ());
            config.set(key + ".yaw", ze.location.getYaw());
            config.set(key + ".pitch", ze.location.getPitch());
            config.set(key + ".block", ze.block.name());
            config.set(key + ".money", ze.money);
            config.set(key + ".exp", ze.exp);
        }

        try {
            config.save(locationsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save fasttp locations: " + e.getMessage());
        }
    }

    public void reload() {
        loadLocations();
    }

    public static class ZoneEntry {
        public final Location location;
        public final Material block;
        public final int money;
        public final int exp;

        public ZoneEntry(Location location, Material block, int money, int exp) {
            this.location = location;
            this.block = block;
            this.money = money;
            this.exp = exp;
        }
    }
}
