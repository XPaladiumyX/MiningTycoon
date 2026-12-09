package skyxnetwork.miningTycoon.managers;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.utils.ColorUtil;
import skyxnetwork.miningTycoon.utils.ItemBuilder;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ItemManager {

    private final MiningTycoon plugin;
    // Changed to LinkedHashMap to preserve insertion order
    private final Map<String, ItemStack> pickaxes = new LinkedHashMap<>();
    private final Map<String, ItemStack> armors = new LinkedHashMap<>();
    private final Map<String, ItemStack> pets = new LinkedHashMap<>();

    private FileConfiguration pickaxesConfig;
    private FileConfiguration armorConfig;
    private FileConfiguration petsConfig;
    private final NamespacedKey itemIdKey;
    private final NamespacedKey itemTypeKey;
    private final Map<String, String> petTextures = new HashMap<>();

    public ItemManager(MiningTycoon plugin) {
        this.plugin = plugin;
        this.itemIdKey = new NamespacedKey(plugin, "item_id");
        this.itemTypeKey = new NamespacedKey(plugin, "item_type");
        loadAllItems();
    }

    public void loadAllItems() {
        pickaxes.clear();
        armors.clear();
        pets.clear();
        petTextures.clear();

        loadPickaxes();
        loadArmor();
        loadPets();

        plugin.getLogger().info("Loaded " + pickaxes.size() + " pickaxes, " +
                armors.size() + " armor pieces, and " +
                pets.size() + " pets");
    }

    private void loadPickaxes() {
        File pickaxesFile = new File(plugin.getDataFolder(), "items/pickaxes.yml");
        if (!pickaxesFile.exists()) {
            plugin.saveResource("items/pickaxes.yml", false);
        }

        pickaxesConfig = YamlConfiguration.loadConfiguration(pickaxesFile);

        for (String key : pickaxesConfig.getKeys(false)) {
            ConfigurationSection section = pickaxesConfig.getConfigurationSection(key);
            if (section == null) continue;

            try {
                Material material = Material.valueOf(section.getString("material", "DIAMOND_PICKAXE"));
                int customModelData = section.getInt("customModelData", 0);
                String name = ColorUtil.translate(section.getString("name", "&7Pickaxe"));
                List<String> lore = ColorUtil.translate(section.getStringList("lore"));
                int efficiency = section.getInt("efficiency", 0);

                ItemStack item = new ItemStack(material);
                ItemMeta meta = item.getItemMeta();

                meta.setDisplayName(name);
                meta.setLore(lore);
                meta.setCustomModelData(customModelData);
                meta.setUnbreakable(true);

                if (efficiency > 0) {
                    meta.addEnchant(Enchantment.EFFICIENCY, efficiency, true);
                }
                meta.addEnchant(Enchantment.UNBREAKING, 255, true);

                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);

                item.setItemMeta(meta);
                applyIdentity(item, "pickaxe", key);
                rewriteExpLore(item, effectiveExpBonus(section.getDouble("expBonus", 0)));
                pickaxes.put(key, item);

            } catch (Exception e) {
                plugin.getLogger().warning("Failed to load pickaxe: " + key + " - " + e.getMessage());
            }
        }
    }

    private void loadArmor() {
        File armorFile = new File(plugin.getDataFolder(), "items/armor.yml");
        if (!armorFile.exists()) {
            plugin.saveResource("items/armor.yml", false);
        }

        armorConfig = YamlConfiguration.loadConfiguration(armorFile);

        for (String key : armorConfig.getKeys(false)) {
            ConfigurationSection section = armorConfig.getConfigurationSection(key);
            if (section == null) continue;

            try {
                Material material = Material.valueOf(section.getString("material", "LEATHER_CHESTPLATE"));
                int customModelData = section.getInt("customModelData", 0);
                String name = ColorUtil.translate(section.getString("name", "&7Armor"));
                List<String> lore = ColorUtil.translate(section.getStringList("lore"));
                String colorString = section.getString("color", "255,255,255");

                ItemStack item = new ItemStack(material);
                LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();

                meta.setDisplayName(name);
                meta.setLore(lore);
                meta.setCustomModelData(customModelData);
                meta.setUnbreakable(true);

                // Parse color
                String[] rgb = colorString.split(",");
                if (rgb.length == 3) {
                    Color color = Color.fromRGB(
                            Integer.parseInt(rgb[0].trim()),
                            Integer.parseInt(rgb[1].trim()),
                            Integer.parseInt(rgb[2].trim())
                    );
                    meta.setColor(color);
                }

                meta.addEnchant(Enchantment.UNBREAKING, 255, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_DYE);

                item.setItemMeta(meta);
                applyIdentity(item, "armor", key);
                rewriteExpLore(item, effectiveExpBonus(section.getDouble("expBonus", 0)));
                armors.put(key, item);

            } catch (Exception e) {
                plugin.getLogger().warning("Failed to load armor: " + key + " - " + e.getMessage());
            }
        }
    }

    private void loadPets() {
        File petsFile = new File(plugin.getDataFolder(), "items/pets.yml");
        if (!petsFile.exists()) {
            plugin.saveResource("items/pets.yml", false);
        }

        petsConfig = YamlConfiguration.loadConfiguration(petsFile);

        for (String key : petsConfig.getKeys(false)) {
            ConfigurationSection section = petsConfig.getConfigurationSection(key);
            if (section == null) continue;

            try {
                String name = ColorUtil.translate(section.getString("name", "&7Pet"));
                List<String> lore = ColorUtil.translate(section.getStringList("lore"));
                String texture = section.getString("texture", "");

                ItemBuilder builder = new ItemBuilder(Material.PLAYER_HEAD)
                        .setName(name)
                        .setLore(lore);

                if (!texture.isEmpty()) {
                    builder.setSkullTexture(texture);
                }

                ItemStack item = builder.build();
                applyIdentity(item, "pet", key);
                rewriteExpLore(item, effectiveExpBonus(section.getDouble("expBonus", 0)));
                pets.put(key, item);
                String skullTexture = getSkullTexture(item);
                if (skullTexture != null) {
                    petTextures.put(key, skullTexture);
                }

            } catch (Exception e) {
                plugin.getLogger().severe("Failed to load pet: " + key);
                e.printStackTrace();
            }
        }
    }

    // Getters
    public ItemStack getPickaxe(String id) {
        ItemStack item = pickaxes.get(id);
        if (item == null) {
            return null;
        }
        ItemStack clone = item.clone();
        PickaxeSpecializationManager specializationManager = plugin.getPickaxeSpecializationManager();
        if (specializationManager != null) {
            specializationManager.applyLore(clone);
        }
        return clone;
    }

    public ItemStack getArmor(String id) {
        ItemStack item = armors.get(id);
        if (item == null) {
            return null;
        }
        ItemStack clone = item.clone();
        ArmorSetBonusManager setBonusManager = plugin.getArmorSetBonusManager();
        if (setBonusManager != null) {
            setBonusManager.applyLore(clone);
        }
        return clone;
    }

    public ItemStack getPet(String id) {
        ItemStack item = pets.get(id);
        return item != null ? item.clone() : null;
    }

    public Set<String> getAllPickaxeIds() {
        // LinkedHashSet preserves order
        return new LinkedHashSet<>(pickaxes.keySet());
    }

    public Set<String> getAllArmorIds() {
        // LinkedHashSet preserves order
        return new LinkedHashSet<>(armors.keySet());
    }

    public Set<String> getAllPetIds() {
        // LinkedHashSet preserves order
        return new LinkedHashSet<>(pets.keySet());
    }

    // Get bonus values from config
    public double getPickaxeExpBonus(String id) {
        return effectiveExpBonus(pickaxesConfig.getDouble(id + ".expBonus", 0));
    }

    public double getPickaxeMoneyBonus(String id) {
        return pickaxesConfig.getDouble(id + ".moneyBonus", 0);
    }

    public int getPickaxeLuckyMinerLevel(String id) {
        return pickaxesConfig.getInt(id + ".luckyMiner", 0);
    }

    public int getPickaxeHasteLevel(String id) {
        String hasteValue = pickaxesConfig.getString(id + ".haste", "0");
        if (hasteValue.contains(",")) {
            String[] parts = hasteValue.split(",");
            return Integer.parseInt(parts[0].trim());
        }
        return pickaxesConfig.getInt(id + ".haste", 0);
    }

    public int getPickaxeHasteDuration(String id) {
        String hasteValue = pickaxesConfig.getString(id + ".haste", "0");
        if (hasteValue.contains(",")) {
            String[] parts = hasteValue.split(",");
            return Integer.parseInt(parts[1].trim());
        }
        return 0;
    }

    public int getPickaxeTempoLevel(String id) {
        return pickaxesConfig.getInt(id + ".tempo", 0);
    }

    public boolean canApplyTempoEnchant(String pickaxeId) {
        return getPickaxeTempoLevel(pickaxeId) > 0;
    }

    public boolean applyTempoEnchant(ItemStack item, int level) {
        if (item == null || level < 1 || level > 5) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }

        lore.removeIf(line -> line.contains("§5Tempo"));
        String enchantLore = getTempoLore(level);
        String descLore = getTempoDescriptionLore(level);
        lore.add(enchantLore);
        lore.add(descLore);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return true;
    }

    public boolean removeTempoEnchant(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        List<String> lore = meta.getLore();
        if (lore == null) {
            return false;
        }
        boolean removedTempo = lore.removeIf(line -> line.contains("§5Tempo"));
        boolean removedDesc = lore.removeIf(line -> line.contains("Community Generator"));
        if (removedTempo || removedDesc) {
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return removedTempo;
    }

    public static String getTempoLore(int level) {
        String[] roman = {"", "I", "II", "III", "IV", "V"};
        return "§5Tempo " + roman[level];
    }

    public static String getTempoDescriptionLore(int level) {
        StringBuilder sb = new StringBuilder();
        sb.append("§7Reduces §6Community Generator §7cooldown by §a");
        sb.append((int)(getCooldownReductionPercentStatic(level) * 100));
        sb.append("%");
        return sb.toString();
    }

    private static double getCooldownReductionPercentStatic(int level) {
        switch (level) {
            case 1: return 0.15;
            case 2: return 0.30;
            case 3: return 0.50;
            case 4: return 0.75;
            case 5: return 1.00;
            default: return 0.0;
        }
    }

    public static int parseTempoLevelFromLore(String lore) {
        if (lore == null || !lore.contains("§5Tempo")) {
            return 0;
        }
        if (lore.contains("Tempo V")) return 5;
        if (lore.contains("Tempo IV")) return 4;
        if (lore.contains("Tempo III")) return 3;
        if (lore.contains("Tempo II")) return 2;
        if (lore.contains("Tempo I")) return 1;
        return 0;
    }

    public int getPickaxeCooldownReductionLevel(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return 0;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) {
            return 0;
        }
        List<String> lore = meta.getLore();
        for (String line : lore) {
            String lower = line.toLowerCase();
            if (lower.contains("tempo")) {
                if (lower.contains("tempo v")) return 5;
                if (lower.contains("tempo iv")) return 4;
                if (lower.contains("tempo iii")) return 3;
                if (lower.contains("tempo ii")) return 2;
                if (lower.contains("tempo i")) return 1;
            }
        }
        return 0;
    }

    public double getCooldownReductionFromPickaxe(ItemStack pickaxe) {
        int level = getPickaxeCooldownReductionLevel(pickaxe);
        return getCooldownReductionPercent(level);
    }

    public double getCooldownReductionPercent(int level) {
        switch (level) {
            case 1: return 0.15;
            case 2: return 0.30;
            case 3: return 0.50;
            case 4: return 0.75;
            case 5: return 1.00;
            default: return 0.0;
        }
    }

    // ==================== VEINMINER ====================
    public int getPickaxeVeinMinerLevel(String id) {
        return pickaxesConfig.getInt(id + ".veinMiner", 0);
    }

    public boolean canApplyVeinMinerEnchant(String pickaxeId) {
        return getPickaxeVeinMinerLevel(pickaxeId) > 0;
    }

    public boolean applyVeinMinerEnchant(ItemStack item, int level) {
        if (item == null || level < 1 || level > 6) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }

        lore.removeIf(line -> line.contains("§dVeinMiner"));
        String enchantLore = getVeinMinerLore(level);
        String descLore = getVeinMinerDescriptionLore(level);
        lore.add(enchantLore);
        lore.add(descLore);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return true;
    }

    public boolean removeVeinMinerEnchant(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        List<String> lore = meta.getLore();
        if (lore == null) {
            return false;
        }
        boolean removedVeinMiner = lore.removeIf(line -> line.contains("§dVeinMiner"));
        boolean removedDesc = lore.removeIf(line -> line.contains("3x3"));
        if (removedVeinMiner || removedDesc) {
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return removedVeinMiner;
    }

    public static String getVeinMinerLore(int level) {
        String[] roman = {"", "I", "II", "III", "IV", "V", "VI"};
        return "§dVeinMiner " + roman[level];
    }

    public static String getVeinMinerDescriptionLore(int level) {
        int chance = getVeinMinerChance(level);
        return "§a" + chance + "% §7Chance to mine a §63x3 §7area";
    }

    public static int getVeinMinerChance(int level) {
        switch (level) {
            case 1: return 10;
            case 2: return 25;
            case 3: return 50;
            case 4: return 65;
            case 5: return 80;
            case 6: return 100;
            default: return 0;
        }
    }

    public static int parseVeinMinerLevelFromLore(String lore) {
        if (lore == null || !lore.contains("§dVeinMiner")) {
            return 0;
        }
        if (lore.contains("VeinMiner VI")) return 6;
        if (lore.contains("VeinMiner V")) return 5;
        if (lore.contains("VeinMiner IV")) return 4;
        if (lore.contains("VeinMiner III")) return 3;
        if (lore.contains("VeinMiner II")) return 2;
        if (lore.contains("VeinMiner I")) return 1;
        return 0;
    }

    public int getPickaxeVeinMinerLevelFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return 0;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) {
            return 0;
        }
        List<String> lore = meta.getLore();
        for (String line : lore) {
            String lower = line.toLowerCase();
            if (lower.contains("veinminer")) {
                if (lower.contains("veinminer vi")) return 6;
                if (lower.contains("veinminer v")) return 5;
                if (lower.contains("veinminer iv")) return 4;
                if (lower.contains("veinminer iii")) return 3;
                if (lower.contains("veinminer ii")) return 2;
                if (lower.contains("veinminer i")) return 1;
            }
        }
        return 0;
    }

    // ==================== GODPICK ====================
    public int getPickaxeGodPickLevel(String id) {
        return pickaxesConfig.getInt(id + ".godPick", 0);
    }

    public boolean hasGodPickEnchant(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) {
            return false;
        }
        List<String> lore = meta.getLore();
        for (String line : lore) {
            if (line.contains("§cGodPick")) {
                return true;
            }
        }
        return false;
    }

    public boolean applyGodPickEnchant(ItemStack item) {
        if (item == null) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }

        lore.removeIf(line -> line.contains("§cGodPick"));
        lore.add("§cGodPick");
        lore.add("§a100% §7Chance to earn §cTriple §7XP & money while mining");
        meta.setLore(lore);
        item.setItemMeta(meta);
        return true;
    }

    public boolean removeGodPickEnchant(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        List<String> lore = meta.getLore();
        if (lore == null) {
            return false;
        }
        boolean removed = lore.removeIf(line -> line.contains("§cGodPick") || line.contains("Triple"));
        if (removed) {
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return removed;
    }

    public double getArmorExpBonus(String id) {
        return effectiveExpBonus(armorConfig.getDouble(id + ".expBonus", 0));
    }

    public double getArmorMoneyBonus(String id) {
        return armorConfig.getDouble(id + ".moneyBonus", 0);
    }

    public double getPetExpBonus(String id) {
        return effectiveExpBonus(petsConfig.getDouble(id + ".expBonus", 0));
    }

    public double getPetMoneyBonus(String id) {
        return petsConfig.getDouble(id + ".moneyBonus", 0);
    }

    // Find item ID from ItemStack. Persistent data is authoritative; the legacy
    // material + custom-model-data lookup only exists for items created before 2.1.0.
    public String getPickaxeId(ItemStack item) {
        String stored = getStoredId(item, "pickaxe");
        if (stored != null && pickaxes.containsKey(stored)) {
            return stored;
        }
        return findLegacyPickaxeId(item);
    }

    public String getArmorId(ItemStack item) {
        String stored = getStoredId(item, "armor");
        if (stored != null && armors.containsKey(stored)) {
            return stored;
        }
        return findLegacyArmorId(item);
    }

    public String getPetId(ItemStack item) {
        String stored = getStoredId(item, "pet");
        if (stored != null && pets.containsKey(stored)) {
            return stored;
        }
        return findLegacyPetId(item);
    }

    /**
     * Adds the persistent identity to existing custom items in a player's
     * inventory. Called on join so pre-2.1.0 items become rename/duplication
     * resistant without changing their appearance or NBT custom-model-data.
     */
    public void stampInventory(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            stampItem(item);
            refreshExpLore(item);
        }
        for (ItemStack item : player.getInventory().getArmorContents()) {
            stampItem(item);
            refreshExpLore(item);
        }
        stampItem(player.getInventory().getItemInOffHand());
        refreshExpLore(player.getInventory().getItemInOffHand());
    }

    public void stampItem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(itemIdKey, PersistentDataType.STRING)
                && meta.getPersistentDataContainer().has(itemTypeKey, PersistentDataType.STRING)) {
            return;
        }

        String type = null;
        String id = null;
        if (item.getType().name().endsWith("_PICKAXE")) {
            id = findLegacyPickaxeId(item);
            type = "pickaxe";
        } else if (isArmorMaterial(item.getType())) {
            id = findLegacyArmorId(item);
            type = "armor";
        } else if (item.getType() == Material.PLAYER_HEAD) {
            id = findLegacyPetId(item);
            type = "pet";
        }

        if (id != null) {
            applyIdentity(item, type, id);
        }
    }

    private String findLegacyPickaxeId(ItemStack item) {
        if (item == null || !item.getType().name().endsWith("_PICKAXE")
                || !item.hasItemMeta() || !item.getItemMeta().hasCustomModelData()) {
            return null;
        }
        int cmd = item.getItemMeta().getCustomModelData();
        for (String id : pickaxes.keySet()) {
            if (materialMatches(pickaxesConfig, id, item.getType())
                    && pickaxesConfig.getInt(id + ".customModelData") == cmd) {
                return id;
            }
        }
        return null;
    }

    private String findLegacyArmorId(ItemStack item) {
        if (item == null || !isArmorMaterial(item.getType())
                || !item.hasItemMeta() || !item.getItemMeta().hasCustomModelData()) {
            return null;
        }
        int cmd = item.getItemMeta().getCustomModelData();
        for (String id : armors.keySet()) {
            if (materialMatches(armorConfig, id, item.getType())
                    && armorConfig.getInt(id + ".customModelData") == cmd) {
                return id;
            }
        }
        return null;
    }

    private String findLegacyPetId(ItemStack item) {
        if (item == null || item.getType() != Material.PLAYER_HEAD || !item.hasItemMeta()) {
            return null;
        }

        ItemMeta meta = item.getItemMeta();
        String name = meta.getDisplayName();
        String texture = getSkullTexture(item);

        for (String id : pets.keySet()) {
            String configName = ColorUtil.translate(petsConfig.getString(id + ".name", ""));
            if (!configName.equals(name)) {
                continue;
            }
            String expectedTexture = petTextures.get(id);
            if (expectedTexture == null || expectedTexture.equals(texture)) {
                return id;
            }
        }
        return null;
    }

    private boolean materialMatches(FileConfiguration config, String id, Material material) {
        String configured = config.getString(id + ".material");
        if (configured == null) {
            return false;
        }
        return configured.equalsIgnoreCase(material.name());
    }

    private boolean isArmorMaterial(Material material) {
        String name = material.name();
        return name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE")
                || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS")
                || material == Material.TURTLE_HELMET;
    }

    private double effectiveExpBonus(double flatBonus) {
        if (flatBonus <= 0) {
            return 0;
        }
        if (!plugin.getConfig().getBoolean("settings.item-exp-compression.enabled", true)) {
            return flatBonus;
        }
        double exponent = plugin.getConfig().getDouble("settings.item-exp-compression.exponent", 0.45);
        double multiplier = plugin.getConfig().getDouble("settings.item-exp-compression.multiplier", 60.0);
        return Math.pow(flatBonus, exponent) * multiplier;
    }

    private void refreshExpLore(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return;
        }
        String pickaxeId = getPickaxeId(item);
        if (pickaxeId != null) {
            rewriteExpLore(item, getPickaxeExpBonus(pickaxeId));
            PickaxeSpecializationManager specializationManager = plugin.getPickaxeSpecializationManager();
            if (specializationManager != null) {
                specializationManager.applyLore(item);
            }
            return;
        }
        String armorId = getArmorId(item);
        if (armorId != null) {
            rewriteExpLore(item, getArmorExpBonus(armorId));
            ArmorSetBonusManager setBonusManager = plugin.getArmorSetBonusManager();
            if (setBonusManager != null) {
                setBonusManager.applyLore(item);
            }
            return;
        }
        String petId = getPetId(item);
        if (petId != null) {
            rewriteExpLore(item, getPetExpBonus(petId));
        }
    }

    private void rewriteExpLore(ItemStack item, double effectiveBonus) {
        if (item == null || !item.hasItemMeta()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) {
            return;
        }
        List<String> lore = meta.getLore();
        if (lore == null) {
            return;
        }
        String replacement = "§3+" + NumberFormatter.format(effectiveBonus) + "✦";
        boolean changed = false;
        for (int i = 0; i < lore.size(); i++) {
            String line = lore.get(i);
            if (line != null && line.contains("✦") && line.contains("§3")) {
                String updated = line.replaceAll("§3\\+?[0-9.,]+(?:[KMBTQ])?✦", replacement);
                if (!updated.equals(line)) {
                    lore.set(i, updated);
                    changed = true;
                }
            }
        }
        if (changed) {
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
    }

    private String getStoredId(ItemStack item, String expectedType) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        String type = meta.getPersistentDataContainer().get(itemTypeKey, PersistentDataType.STRING);
        if (type == null || !type.equals(expectedType)) {
            return null;
        }
        return meta.getPersistentDataContainer().get(itemIdKey, PersistentDataType.STRING);
    }

    private void applyIdentity(ItemStack item, String type, String id) {
        if (item == null || type == null || id == null) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        meta.getPersistentDataContainer().set(itemTypeKey, PersistentDataType.STRING, type);
        meta.getPersistentDataContainer().set(itemIdKey, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
    }

    private String getSkullTexture(ItemStack item) {
        if (item == null || item.getType() != Material.PLAYER_HEAD || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (!(meta instanceof SkullMeta skullMeta)) {
            return null;
        }
        PlayerProfile profile = skullMeta.getPlayerProfile();
        if (profile == null) {
            return null;
        }
        for (ProfileProperty property : profile.getProperties()) {
            if (property.getName().equals("textures")) {
                return property.getValue();
            }
        }
        return null;
    }

    // Save methods for editing items via GUI
    public void savePickaxe(String id, ConfigurationSection data) throws IOException {
        pickaxesConfig.set(id, data);
        File pickaxesFile = new File(plugin.getDataFolder(), "items/pickaxes.yml");
        pickaxesConfig.save(pickaxesFile);
        loadPickaxes();
    }

    public void saveArmor(String id, ConfigurationSection data) throws IOException {
        armorConfig.set(id, data);
        File armorFile = new File(plugin.getDataFolder(), "items/armor.yml");
        armorConfig.save(armorFile);
        loadArmor();
    }

    public void savePet(String id, ConfigurationSection data) throws IOException {
        petsConfig.set(id, data);
        File petsFile = new File(plugin.getDataFolder(), "items/pets.yml");
        petsConfig.save(petsFile);
        loadPets();
    }

    public void deletePickaxe(String id) throws IOException {
        pickaxesConfig.set(id, null);
        File pickaxesFile = new File(plugin.getDataFolder(), "items/pickaxes.yml");
        pickaxesConfig.save(pickaxesFile);
        loadPickaxes();
    }

    public void deleteArmor(String id) throws IOException {
        armorConfig.set(id, null);
        File armorFile = new File(plugin.getDataFolder(), "items/armor.yml");
        armorConfig.save(armorFile);
        loadArmor();
    }

    public void deletePet(String id) throws IOException {
        petsConfig.set(id, null);
        File petsFile = new File(plugin.getDataFolder(), "items/pets.yml");
        petsConfig.save(petsFile);
        loadPets();
    }

    public FileConfiguration getPickaxesConfig() {
        return pickaxesConfig;
    }

    public FileConfiguration getArmorConfig() {
        return armorConfig;
    }

    public FileConfiguration getPetsConfig() {
        return petsConfig;
    }
}