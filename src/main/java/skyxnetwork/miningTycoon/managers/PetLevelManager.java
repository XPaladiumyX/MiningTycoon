package skyxnetwork.miningTycoon.managers;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.ActionBarUtil;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Per-pet levels, EXP and evolution stages. The equipped pet gains EXP from
 * ore blocks; each level and evolution increases its EXP and coin bonus.
 */
public class PetLevelManager {

    private final MiningTycoon plugin;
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

    public int getLevel(PlayerData data, String petId) {
        return Math.max(1, Math.min(maxLevel, data.getPetLevel(petId)));
    }

    public double getExperience(PlayerData data, String petId) {
        return Math.max(0.0, data.getPetExperience(petId));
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

    public double getExpBonus(PlayerData data, String petId) {
        return plugin.getItemManager().getPetExpBonus(petId)
                * getBonusMultiplier(getLevel(data, petId));
    }

    public double getMoneyBonus(PlayerData data, String petId) {
        return plugin.getItemManager().getPetMoneyBonus(petId)
                * getBonusMultiplier(getLevel(data, petId));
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

    public void recordMine(Player player, int zone) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet == null) {
            return;
        }
        String petId = plugin.getItemManager().getPetId(helmet);
        if (petId != null) {
            gainExperience(player, petId, getExpPerOre(zone));
        }
    }

    public void gainExperience(Player player, String petId, double amount) {
        if (petId == null || amount <= 0) {
            return;
        }
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        data.discoverPet(petId);

        int beforeLevel = getLevel(data, petId);
        if (beforeLevel >= maxLevel) {
            return;
        }
        int beforeStage = getStage(beforeLevel);
        double experience = getExperience(data, petId) + amount;
        int level = beforeLevel;
        while (level < maxLevel) {
            int needed = getExperienceNeeded(level);
            if (needed <= 0 || experience < needed) {
                break;
            }
            experience -= needed;
            level++;
        }
        if (level == beforeLevel) {
            data.setPetExperience(petId, experience);
            return;
        }

        data.setPetLevel(petId, level);
        data.setPetExperience(petId, experience);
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

        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet != null && petId.equals(plugin.getItemManager().getPetId(helmet))) {
            applyLore(player, helmet);
        }
    }

    /**
     * Rebuilds a pet item from its clean template with current level, stage and
     * bonus values. Used by the GUI, on equip and after level-ups.
     */
    public ItemStack buildPetItem(Player player, String petId) {
        ItemStack item = plugin.getItemManager().getPet(petId);
        if (item == null) {
            return new ItemStack(Material.BONE);
        }
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int level = getLevel(data, petId);
        double experience = getExperience(data, petId);
        int needed = getExperienceNeeded(level);
        int stage = getStage(level);

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String baseName = meta.hasDisplayName() ? meta.getDisplayName()
                    : "§d" + getPetName(petId);
            meta.setDisplayName(baseName + " §8[§eLv " + level + "§8]");
            List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
            String bonusLine = "§8« §3+" + NumberFormatter.format(getExpBonus(data, petId))
                    + "✦ §8| §6+" + NumberFormatter.format(getMoneyBonus(data, petId)) + "⛁ §8»";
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
            item.setItemMeta(meta);
        }
        return item;
    }

    public void applyLore(Player player, ItemStack item) {
        String petId = plugin.getItemManager().getPetId(item);
        if (petId == null) {
            return;
        }
        ItemStack display = buildPetItem(player, petId);
        if (display.getType() == item.getType() && display.getItemMeta() != null) {
            item.setItemMeta(display.getItemMeta());
        }
    }

    public void refreshInventoryLore(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            applyLore(player, item);
        }
        for (ItemStack item : player.getInventory().getArmorContents()) {
            applyLore(player, item);
        }
        applyLore(player, player.getInventory().getItemInOffHand());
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
