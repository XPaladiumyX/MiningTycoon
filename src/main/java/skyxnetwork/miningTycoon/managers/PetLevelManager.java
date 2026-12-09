package skyxnetwork.miningTycoon.managers;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.ActionBarUtil;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Per-item pet levels, EXP and evolution stages. The equipped pet gains EXP
 * from ore blocks; each level and evolution increases its EXP and coin bonus.
 *
 * <p>Progression is stored on the pet ItemStack itself so trading, auction
 * houses and other item-transfer systems move the level and stats with the
 * item.</p>
 */
public class PetLevelManager {

    private final MiningTycoon plugin;
    private final NamespacedKey petLevelKey;
    private final NamespacedKey petExpKey;
    private int maxLevel = 50;
    private double expPerOreBase = 1.0;
    private double expPerOrePerZone = 0.2;
    private double expRequirementCoefficient = 4.0;
    private double expRequirementExponent = 1.5;
    private double bonusPerLevel = 0.02;
    private List<Integer> evolutionLevels = new ArrayList<>();
    private List<Double> evolutionBonus = new ArrayList<>();

    public PetLevelManager(MiningTycoon plugin) {
        this.plugin = plugin;
        this.petLevelKey = new NamespacedKey(plugin, "pet_level");
        this.petExpKey = new NamespacedKey(plugin, "pet_exp");
        reload();
    }

    public void reload() {
        FileConfiguration config = plugin.getConfig();
        maxLevel = Math.max(1, config.getInt("pets.max-level", 50));
        expPerOreBase = Math.max(0.1, config.getDouble("pets.exp-per-ore-base", 1.0));
        expPerOrePerZone = Math.max(0.0, config.getDouble("pets.exp-per-ore-per-zone", 0.2));
        expRequirementCoefficient = Math.max(0.1,
                config.getDouble("pets.exp-requirement-coefficient", 4.0));
        expRequirementExponent = Math.max(0.1,
                config.getDouble("pets.exp-requirement-exponent", 1.5));
        bonusPerLevel = Math.max(0.0, config.getDouble("pets.bonus-per-level", 0.02));

        List<Integer> levels = new ArrayList<>(config.getIntegerList("pets.evolution-levels"));
        if (levels.isEmpty()) {
            levels = new ArrayList<>(List.of(10, 25, 50));
        }
        levels.removeIf(threshold -> threshold == null || threshold <= 0);
        levels.sort(Comparator.naturalOrder());
        evolutionLevels = levels;

        List<Double> bonuses = new ArrayList<>(config.getDoubleList("pets.evolution-bonus"));
        if (bonuses.isEmpty()) {
            bonuses = new ArrayList<>(List.of(0.0, 0.10, 0.25, 0.50));
        }
        while (bonuses.size() < evolutionLevels.size() + 1) {
            bonuses.add(0.0);
        }
        evolutionBonus = bonuses;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public int getExperienceNeeded(int level) {
        if (level >= maxLevel) {
            return 0;
        }
        return Math.max(1, (int) Math.round(expRequirementCoefficient
                * Math.pow(Math.max(1, level), expRequirementExponent)));
    }

    public int getStage(int level) {
        int stage = 1;
        for (int threshold : evolutionLevels) {
            if (level >= threshold) {
                stage++;
            }
        }
        return Math.min(stage, evolutionBonus.size());
    }

    public String getStageName(int stage) {
        return "Stage " + roman(stage);
    }

    public double getBonusMultiplier(int level) {
        int stage = getStage(level);
        double evolution = evolutionBonus.isEmpty() ? 0.0
                : evolutionBonus.get(Math.max(0, Math.min(evolutionBonus.size() - 1, stage - 1)));
        return 1.0 + bonusPerLevel * Math.max(0, level - 1) + evolution;
    }

    public int getLevel(ItemStack item) {
        if (item == null || !item.hasItemMeta() || item.getItemMeta() == null) {
            return 1;
        }
        Integer stored = item.getItemMeta().getPersistentDataContainer()
                .get(petLevelKey, PersistentDataType.INTEGER);
        int level = stored == null ? 1 : stored;
        return Math.max(1, Math.min(maxLevel, level));
    }

    public double getExperience(ItemStack item) {
        if (item == null || !item.hasItemMeta() || item.getItemMeta() == null) {
            return 0.0;
        }
        Double stored = item.getItemMeta().getPersistentDataContainer()
                .get(petExpKey, PersistentDataType.DOUBLE);
        return stored == null ? 0.0 : Math.max(0.0, stored);
    }

    public boolean hasProgress(ItemStack item) {
        if (item == null || !item.hasItemMeta() || item.getItemMeta() == null) {
            return false;
        }
        PersistentDataContainer container = item.getItemMeta().getPersistentDataContainer();
        return container.has(petLevelKey, PersistentDataType.INTEGER)
                || container.has(petExpKey, PersistentDataType.DOUBLE);
    }

    private void setProgress(ItemStack item, int level, double experience, boolean updateLore) {
        if (item == null || !item.hasItemMeta()) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(petLevelKey, PersistentDataType.INTEGER, Math.max(1, level));
        container.set(petExpKey, PersistentDataType.DOUBLE, Math.max(0.0, experience));
        item.setItemMeta(meta);
        if (updateLore) {
            applyLore(item);
        }
    }

    public double getExpBonus(ItemStack item) {
        String petId = plugin.getItemManager().getPetId(item);
        if (petId == null) {
            return 0.0;
        }
        return plugin.getItemManager().getPetExpBonus(petId)
                * getBonusMultiplier(getLevel(item));
    }

    public double getMoneyBonus(ItemStack item) {
        String petId = plugin.getItemManager().getPetId(item);
        if (petId == null) {
            return 0.0;
        }
        return plugin.getItemManager().getPetMoneyBonus(petId)
                * getBonusMultiplier(getLevel(item));
    }

    public double getExpPerOre(int zone) {
        return Math.max(0.1, expPerOreBase + expPerOrePerZone * Math.max(0, zone));
    }

    public String getPetName(String petId) {
        ItemStack item = plugin.getItemManager().getPet(petId);
        if (item != null && item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            return ChatColor.stripColor(item.getItemMeta().getDisplayName());
        }
        return petId;
    }

    public List<ItemStack> getOwnedPetItems(Player player) {
        List<ItemStack> items = new ArrayList<>();
        addPetItems(items, player.getInventory().getContents());
        addPetItems(items, player.getEnderChest().getContents());
        addIfMissing(items, player.getInventory().getHelmet());
        addIfMissing(items, player.getInventory().getChestplate());
        addIfMissing(items, player.getInventory().getLeggings());
        addIfMissing(items, player.getInventory().getBoots());
        addIfMissing(items, player.getInventory().getItemInOffHand());
        return items;
    }

    private void addPetItems(List<ItemStack> items, ItemStack[] contents) {
        if (contents == null) {
            return;
        }
        for (ItemStack item : contents) {
            if (item != null && plugin.getItemManager().getPetId(item) != null) {
                items.add(item);
            }
        }
    }

    private void addIfMissing(List<ItemStack> items, ItemStack item) {
        if (item == null || plugin.getItemManager().getPetId(item) == null) {
            return;
        }
        for (ItemStack existing : items) {
            if (existing.isSimilar(item)) {
                return;
            }
        }
        items.add(item);
    }

    /**
     * Migrates the old player-bound pet levels from 2.5.0 and 2.5.1 onto the
     * player's current pet items. The old maps are cleared afterwards so a
     * freshly bought pet cannot inherit an old account-wide level.
     */
    public void migrateLegacyLevels(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        Map<String, Integer> levels = data.getPetLevels();
        Map<String, Double> experiences = data.getPetExperiences();
        if (levels.isEmpty() && experiences.isEmpty()) {
            return;
        }

        for (ItemStack item : getOwnedPetItems(player)) {
            if (hasProgress(item)) {
                continue;
            }
            String petId = plugin.getItemManager().getPetId(item);
            if (petId == null) {
                continue;
            }
            int level = Math.max(1, Math.min(maxLevel, levels.getOrDefault(petId, 1)));
            double experience = Math.max(0.0, experiences.getOrDefault(petId, 0.0));
            if (level <= 1 && experience <= 0.0) {
                continue;
            }
            setProgress(item, level, experience, true);
        }

        data.setPetLevels(new HashMap<>());
        data.setPetExperiences(new HashMap<>());
        plugin.getDataStorage().savePlayerData(player.getUniqueId(), data);
    }

    public void recordMine(Player player, int zone) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet == null || plugin.getItemManager().getPetId(helmet) == null) {
            return;
        }
        gainExperience(player, helmet, getExpPerOre(zone));
    }

    public void gainExperience(Player player, ItemStack petItem, double amount) {
        String petId = plugin.getItemManager().getPetId(petItem);
        if (petId == null || amount <= 0) {
            return;
        }
        int beforeLevel = getLevel(petItem);
        if (beforeLevel >= maxLevel) {
            return;
        }
        int beforeStage = getStage(beforeLevel);
        double experience = getExperience(petItem) + amount;
        int level = beforeLevel;
        while (level < maxLevel) {
            int needed = getExperienceNeeded(level);
            if (needed <= 0 || experience < needed) {
                break;
            }
            experience -= needed;
            level++;
        }

        boolean leveledUp = level > beforeLevel;
        setProgress(petItem, level, experience, leveledUp);
        if (!leveledUp) {
            return;
        }

        int afterStage = getStage(level);
        String name = getPetName(petId);
        if (afterStage > beforeStage) {
            int bonusPercent = (int) Math.round((getBonusMultiplier(level) - 1.0) * 100);
            player.sendMessage("§d§lPET EVOLUTION §8» §f" + name
                    + " §7evolved to §d" + getStageName(afterStage)
                    + " §8(§a+" + bonusPercent + "% pet bonus§8)");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.4f);
        } else {
            ActionBarUtil.sendActionBar(player, "§dPet Level Up §8» §f" + name
                    + " §7is now level §e" + level + "§7.");
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.8f);
        }
        if (level >= maxLevel) {
            player.sendMessage("§d§lPET MAX LEVEL §8» §f" + name + " §7reached §d"
                    + getStageName(getStage(level)) + " §7at level §e" + maxLevel + "§7!");
        }
    }

    /**
     * Rebuilds a pet display item from its clean template while preserving the
     * item-bound level and EXP stored on the source ItemStack.
     */
    public ItemStack buildPetItem(ItemStack source) {
        if (source == null) {
            return new ItemStack(Material.BONE);
        }
        String petId = plugin.getItemManager().getPetId(source);
        if (petId == null) {
            return source.clone();
        }
        ItemStack base = plugin.getItemManager().getPet(petId);
        ItemStack display = source.clone();
        ItemMeta meta = display.getItemMeta();
        if (meta == null) {
            return display;
        }

        int level = getLevel(source);
        double experience = getExperience(source);
        int needed = getExperienceNeeded(level);
        int stage = getStage(level);
        String baseName = base != null && base.hasItemMeta()
                && base.getItemMeta() != null && base.getItemMeta().hasDisplayName()
                ? base.getItemMeta().getDisplayName() : "§d" + getPetName(petId);
        meta.setDisplayName(baseName + " §8[§eLv " + level + "§8]");

        List<String> lore = base != null && base.hasItemMeta()
                && base.getItemMeta() != null && base.getItemMeta().hasLore()
                ? new ArrayList<>(base.getItemMeta().getLore()) : new ArrayList<>();
        String bonusLine = "§8« §3+" + NumberFormatter.format(getExpBonus(source))
                + "✦ §8| §6+" + NumberFormatter.format(getMoneyBonus(source)) + "⛁ §8»";
        boolean replaced = false;
        for (int i = 0; i < lore.size(); i++) {
            if (lore.get(i) != null && lore.get(i).contains("✦")) {
                lore.set(i, bonusLine);
                replaced = true;
            }
        }
        if (!replaced) {
            lore.add(bonusLine);
        }
        lore.add("");
        lore.add("§d§lPET PROGRESS");
        lore.add("§7Level: §e" + level + "§7/§e" + maxLevel);
        lore.add("§7Stage: §d" + getStageName(stage));
        if (level >= maxLevel) {
            lore.add("§7EXP: §aMAX LEVEL");
        } else {
            lore.add("§7EXP: §e" + NumberFormatter.format(experience)
                    + "§7/§e" + NumberFormatter.format(needed));
            lore.add(progressBar(experience, needed));
        }
        lore.add("");
        lore.add("§7Mine ore blocks with this pet");
        lore.add("§7equipped to earn pet EXP.");
        meta.setLore(lore);
        display.setItemMeta(meta);
        return display;
    }

    public void applyLore(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return;
        }
        if (plugin.getItemManager().getPetId(item) == null) {
            return;
        }
        ItemStack display = buildPetItem(item);
        if (display.getType() == item.getType() && display.getItemMeta() != null) {
            item.setItemMeta(display.getItemMeta());
        }
    }

    public void refreshInventoryLore(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            applyLore(item);
        }
        for (ItemStack item : player.getEnderChest().getContents()) {
            applyLore(item);
        }
        applyLore(player.getInventory().getHelmet());
        applyLore(player.getInventory().getChestplate());
        applyLore(player.getInventory().getLeggings());
        applyLore(player.getInventory().getBoots());
        applyLore(player.getInventory().getItemInOffHand());
    }

    private String progressBar(double experience, int needed) {
        int filled = needed <= 0 ? 10
                : (int) Math.round(10.0 * Math.min(experience, needed) / needed);
        StringBuilder builder = new StringBuilder("§8[");
        for (int i = 0; i < 10; i++) {
            builder.append(i < filled ? "§a▇" : "§7▇");
        }
        return builder.append("§8]").toString();
    }

    private String roman(int value) {
        return switch (value) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            default -> String.valueOf(value);
        };
    }
}
