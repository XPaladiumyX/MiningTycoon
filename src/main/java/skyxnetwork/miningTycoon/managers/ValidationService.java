package skyxnetwork.miningTycoon.managers;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Startup/administrative consistency checks for item configs, DeluxeMenus
 * shop IDs, mines, portals and player-data versions.
 */
public class ValidationService {

    private static final Pattern SHOP_COMMAND = Pattern.compile(
            "give(item|armor|pet)\\s+(\\S+)", Pattern.CASE_INSENSITIVE);

    private final MiningTycoon plugin;

    public ValidationService(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public Report validate() {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        validateSettings(errors, warnings);
        validateItems(errors, warnings);
        validateShops(errors, warnings);
        validateMines(errors, warnings);
        validatePortals(errors, warnings);
        validatePlayerData(warnings);

        return new Report(errors, warnings);
    }

    public void validateAndLog() {
        Report report = validate();
        if (report.errors().isEmpty() && report.warnings().isEmpty()) {
            plugin.getLogger().info("Validation: OK");
            return;
        }
        plugin.getLogger().warning("Validation: " + report.errors().size() + " error(s), "
                + report.warnings().size() + " warning(s)");
        for (String error : report.errors()) {
            plugin.getLogger().warning("[Validate] ERROR: " + error);
        }
        for (String warning : report.warnings()) {
            plugin.getLogger().warning("[Validate] " + warning);
        }
    }

    private void validateSettings(List<String> errors, List<String> warnings) {
        if (plugin.getConfig().getInt("settings.max-level", 2100) <= 0) {
            errors.add("settings.max-level must be greater than 0.");
        }
        if (plugin.getConfig().getDouble("settings.level-curve.coefficient", 60) <= 0) {
            errors.add("settings.level-curve.coefficient must be greater than 0.");
        }
        if (plugin.getConfig().getDouble("settings.level-curve.exponent", 2) <= 0) {
            errors.add("settings.level-curve.exponent must be greater than 0.");
        }
        double compression = plugin.getConfig().getDouble("settings.item-exp-compression.exponent", 0.45);
        if (compression <= 0 || compression > 1) {
            warnings.add("settings.item-exp-compression.exponent is usually between 0.1 and 1.0.");
        }
        String worldName = plugin.getConfig().getString("settings.world-name", "mining_tycoon");
        if (Bukkit.getWorld(worldName) == null) {
            warnings.add("Mining world '" + worldName + "' is not loaded.");
        }
        String databaseType = plugin.getConfig().getString("database.type", "yaml");
        if (!databaseType.equalsIgnoreCase("yaml")) {
            warnings.add("database.type='" + databaseType + "' is not implemented; YAML is used.");
        }
    }

    private void validateItems(List<String> errors, List<String> warnings) {
        File itemsDir = new File(plugin.getDataFolder(), "items");
        validateItemFile(new File(itemsDir, "pickaxes.yml"), "pickaxe", errors, warnings);
        validateItemFile(new File(itemsDir, "armor.yml"), "armor", errors, warnings);
        validateItemFile(new File(itemsDir, "pets.yml"), "pet", errors, warnings);

        if (plugin.getItemManager().getAllPickaxeIds().isEmpty()) {
            errors.add("No pickaxes loaded from items/pickaxes.yml.");
        }
        if (plugin.getItemManager().getAllArmorIds().isEmpty()) {
            errors.add("No armor loaded from items/armor.yml.");
        }
        if (plugin.getItemManager().getAllPetIds().isEmpty()) {
            errors.add("No pets loaded from items/pets.yml.");
        }
    }

    private void validateItemFile(File file, String type, List<String> errors, List<String> warnings) {
        if (!file.exists()) {
            errors.add("Missing item file: " + file.getName());
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        Set<Integer> modelData = new HashSet<>();
        int entries = 0;
        for (String id : config.getKeys(false)) {
            ConfigurationSection section = config.getConfigurationSection(id);
            if (section == null) {
                continue;
            }
            entries++;
            if (!type.equals("pet")) {
                Material material = Material.matchMaterial(section.getString("material", ""));
                if (material == null) {
                    errors.add(type + " '" + id + "' has an unknown material.");
                } else if (type.equals("pickaxe") && !material.name().endsWith("_PICKAXE")) {
                    warnings.add(type + " '" + id + "' uses non-pickaxe material " + material.name() + ".");
                } else if (type.equals("armor") && !isArmor(material)) {
                    warnings.add(type + " '" + id + "' uses non-armor material " + material.name() + ".");
                }

                int cmd = section.getInt("customModelData", 0);
                if (cmd <= 0) {
                    warnings.add(type + " '" + id + "' has no positive customModelData.");
                } else if (!modelData.add(cmd)) {
                    errors.add(type + " '" + id + "' reuses customModelData " + cmd + ".");
                }
            }
            if (section.getDouble("expBonus", 0) < 0 || section.getDouble("moneyBonus", 0) < 0) {
                errors.add(type + " '" + id + "' has a negative bonus.");
            }
            if (type.equals("pet")) {
                String texture = section.getString("texture", "");
                if (texture.isBlank()) {
                    warnings.add("pet '" + id + "' has no texture.");
                } else if (texture.toLowerCase(Locale.ROOT).startsWith("hdb-")
                        && Bukkit.getPluginManager().getPlugin("HeadDatabase") == null) {
                    warnings.add("pet '" + id + "' uses HeadDatabase but HeadDatabase is missing.");
                }
            }
        }
        if (entries == 0) {
            errors.add(type + " file " + file.getName() + " has no entries.");
        }
        int loaded = switch (type) {
            case "pickaxe" -> plugin.getItemManager().getAllPickaxeIds().size();
            case "armor" -> plugin.getItemManager().getAllArmorIds().size();
            default -> plugin.getItemManager().getAllPetIds().size();
        };
        if (loaded < entries) {
            warnings.add(type + " file has " + entries + " entries but only " + loaded + " loaded.");
        }
    }

    private void validateShops(List<String> errors, List<String> warnings) {
        if (Bukkit.getPluginManager().getPlugin("DeluxeMenus") == null) {
            warnings.add("DeluxeMenus is not installed; shop ID validation skipped.");
            return;
        }
        File menuDir = new File(plugin.getDataFolder().getParentFile(), "DeluxeMenus/gui_menus");
        if (!menuDir.isDirectory()) {
            warnings.add("DeluxeMenus gui_menus directory not found; shop ID validation skipped.");
            return;
        }

        Set<String> shopPickaxes = new HashSet<>();
        Set<String> shopArmor = new HashSet<>();
        Set<String> shopPets = new HashSet<>();
        File[] files = menuDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            warnings.add("Could not list DeluxeMenus menu files.");
            return;
        }
        for (File file : files) {
            String text;
            try {
                text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            } catch (IOException exception) {
                warnings.add("Could not read menu " + file.getName() + ".");
                continue;
            }
            Matcher matcher = SHOP_COMMAND.matcher(text);
            while (matcher.find()) {
                String kind = matcher.group(1).toLowerCase(Locale.ROOT);
                String id = matcher.group(2).replace("\"", "").replace("'", "");
                switch (kind) {
                    case "item" -> shopPickaxes.add(id);
                    case "armor" -> shopArmor.add(id);
                    case "pet" -> shopPets.add(id);
                    default -> {
                    }
                }
            }
        }

        checkShopIds("pickaxe", shopPickaxes, plugin.getItemManager().getAllPickaxeIds(), errors, warnings);
        checkShopIds("armor", shopArmor, plugin.getItemManager().getAllArmorIds(), errors, warnings);
        checkShopIds("pet", shopPets, plugin.getItemManager().getAllPetIds(), errors, warnings);
    }

    private void checkShopIds(String type, Set<String> shopIds, Set<String> itemIds,
                              List<String> errors, List<String> warnings) {
        for (String id : shopIds) {
            if (!itemIds.contains(id)) {
                errors.add("DeluxeMenus references unknown " + type + " ID '" + id + "'.");
            }
        }
        for (String id : itemIds) {
            // Crafted-only items are intentionally absent from DeluxeMenus shops.
            if (id.equals("ascendant_pickaxe")) {
                continue;
            }
            if (!shopIds.contains(id)) {
                warnings.add(type + " '" + id + "' is not referenced by any DeluxeMenus menu.");
            }
        }
    }

    private void validateMines(List<String> errors, List<String> warnings) {
        if (plugin.getMineManager().getTotalBlockCount() == 0) {
            errors.add("No mine block rewards loaded.");
        }
        if (plugin.getZoneManager().getZoneCount() == 0) {
            errors.add("No zone requirements loaded.");
        }
        int fastTp = plugin.getFastTPManager().getAllZones().size();
        if (fastTp == 0) {
            errors.add("No FastTP locations loaded.");
        } else if (fastTp < 40) {
            warnings.add("Only " + fastTp + "/40 FastTP locations are configured.");
        }
        for (int zone = 2; zone <= 40; zone++) {
            if (plugin.getZoneManager().getZoneRequirement(zone) <= 0) {
                warnings.add("Zone " + zone + " has no level requirement.");
            }
        }
    }

    private void validatePortals(List<String> errors, List<String> warnings) {
        ConfigurationSection portals = plugin.getConfig().getConfigurationSection("prestige.portals");
        if (portals == null) {
            warnings.add("No prestige.portals section configured.");
            return;
        }
        for (String id : portals.getKeys(false)) {
            ConfigurationSection portal = portals.getConfigurationSection(id);
            if (portal == null) {
                continue;
            }
            String world = portal.getString("world", "");
            if (Bukkit.getWorld(world) == null) {
                warnings.add("Prestige portal '" + id + "' points to unloaded world '" + world + "'.");
            }
            String type = portal.getString("type", "");
            if (plugin.getConfig().getConfigurationSection("prestige." + type) == null) {
                errors.add("Prestige portal '" + id + "' references missing prestige." + type + ".");
            }
            if (portal.getInt("level-requirement", 0) <= 0) {
                warnings.add("Prestige portal '" + id + "' has no level requirement.");
            }
        }
    }

    private void validatePlayerData(List<String> warnings) {
        File folder = new File(plugin.getDataFolder(), "playerdata");
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            return;
        }
        int missingVersion = 0;
        for (File file : files) {
            try {
                YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
                if (!config.contains("data-version")) {
                    missingVersion++;
                }
            } catch (RuntimeException ignored) {
                // Corrupt files are handled by DataStorage.
            }
        }
        if (missingVersion > 0) {
            warnings.add(missingVersion + " player file(s) have no data-version yet "
                    + "(they will be migrated on load/autosave).");
        }
    }

    private boolean isArmor(Material material) {
        String name = material.name();
        return name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE")
                || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS")
                || material == Material.TURTLE_HELMET;
    }

    public record Report(List<String> errors, List<String> warnings) {
        public boolean isValid() {
            return errors.isEmpty();
        }
    }
}
