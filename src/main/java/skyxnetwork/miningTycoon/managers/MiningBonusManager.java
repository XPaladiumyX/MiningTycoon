package skyxnetwork.miningTycoon.managers;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import skyxnetwork.miningTycoon.MiningTycoon;

/**
 * Combines item-based mining bonuses additively. Flat pickaxe, armor and pet
 * bonuses are added to the block reward; percentage bonuses from armor sets,
 * Fortune and future pet effects are summed before being applied.
 */
public class MiningBonusManager {

    private final MiningTycoon plugin;

    public MiningBonusManager(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public double getExpMultiplier(Player player, ItemStack tool) {
        double armorSet = plugin.getArmorSetBonusManager().getBonuses(player).expMultiplier() - 1.0;
        double specialization = plugin.getPickaxeSpecializationManager()
                .getExpMultiplier(tool) - 1.0;
        var data = plugin.getPlayerDataManager().getPlayerData(player);
        double zentium = plugin.getZentiumShopManager().getExpBonus(data);
        double rebirth = plugin.getRebirthForgeManager().getCoreExpBonus(data);
        return 1.0 + armorSet + specialization + zentium + rebirth;
    }

    public double getCoinMultiplier(Player player, ItemStack tool) {
        double armorSet = plugin.getArmorSetBonusManager().getBonuses(player).moneyMultiplier() - 1.0;
        double specialization = plugin.getPickaxeSpecializationManager()
                .getCoinMultiplier(tool) - 1.0;
        var data = plugin.getPlayerDataManager().getPlayerData(player);
        double zentium = plugin.getZentiumShopManager().getCoinBonus(data);
        double rebirth = plugin.getRebirthForgeManager().getCoreCoinBonus(data);
        return 1.0 + armorSet + specialization + zentium + rebirth;
    }

    public int getPermanentHasteLevel(Player player, ItemStack tool) {
        int armorSet = plugin.getArmorSetBonusManager().getBonuses(player).hasteLevel();
        int specialization = plugin.getPickaxeSpecializationManager()
                .getPermanentHasteLevel(tool);
        return Math.min(4, armorSet + specialization);
    }

    public int getHasteProcLevel(Player player, ItemStack tool, int baseHasteLevel) {
        // The config's Haste tiers 1/2 map to Haste I and tier 3 maps to Haste II.
        int proc = baseHasteLevel <= 0 ? 0 : (baseHasteLevel >= 3 ? 2 : 1);
        if (plugin.getPickaxeSpecializationManager().getType(tool)
                == PickaxeSpecializationManager.Type.VELOCITY) {
            proc += plugin.getPickaxeSpecializationManager().getVelocityHasteProcBonus();
        }
        return Math.min(4, getPermanentHasteLevel(player, tool) + proc);
    }

    public int getLuckyChance(Player player, ItemStack tool) {
        int tier = 0;
        String pickaxeId = plugin.getItemManager().getPickaxeId(tool);
        if (pickaxeId != null) {
            tier = plugin.getItemManager().getPickaxeLuckyMinerLevel(pickaxeId);
        }
        if (plugin.getPickaxeSpecializationManager().getType(tool)
                == PickaxeSpecializationManager.Type.FORTUNE) {
            tier = Math.min(5, tier + plugin.getPickaxeSpecializationManager()
                    .getFortuneLuckyTierBonus());
        }
        int chance = luckyChanceForTier(tier);
        chance += (int) Math.round(
                plugin.getArmorSetBonusManager().getBonuses(player).luckyChance());
        chance += (int) Math.round(plugin.getZentiumShopManager()
                .getLuckyBonus(plugin.getPlayerDataManager().getPlayerData(player)));
        return chance;
    }

    public int getVeinChance(Player player, ItemStack tool) {
        int level = getVeinMinerLevel(tool);
        int chance;
        if (plugin.getPickaxeSpecializationManager().getType(tool)
                == PickaxeSpecializationManager.Type.VELOCITY) {
            chance = level > 0
                    ? veinChanceForLevel(level) + (int) Math.round(
                    plugin.getPickaxeSpecializationManager().getVeinChance(tool))
                    : (int) Math.round(
                    plugin.getPickaxeSpecializationManager().getVelocityBaseVeinChance());
        } else {
            chance = veinChanceForLevel(level);
        }
        chance += (int) Math.round(plugin.getZentiumShopManager()
                .getVeinBonus(plugin.getPlayerDataManager().getPlayerData(player)));
        return Math.min(100, chance);
    }

    private int getVeinMinerLevel(ItemStack tool) {
        if (tool == null) {
            return 0;
        }
        String pickaxeId = plugin.getItemManager().getPickaxeId(tool);
        if (pickaxeId != null) {
            int configLevel = plugin.getItemManager().getPickaxeVeinMinerLevel(pickaxeId);
            if (configLevel > 0) {
                return configLevel;
            }
        }
        return plugin.getItemManager().getPickaxeVeinMinerLevelFromItem(tool);
    }

    public static int luckyChanceForTier(int tier) {
        return switch (Math.max(0, Math.min(5, tier))) {
            case 1 -> 15;
            case 2 -> 35;
            case 3 -> 50;
            case 4 -> 65;
            case 5 -> 80;
            default -> 0;
        };
    }

    public static int veinChanceForLevel(int level) {
        return switch (Math.max(0, Math.min(6, level))) {
            case 1 -> 10;
            case 2 -> 25;
            case 3 -> 50;
            case 4 -> 65;
            case 5 -> 80;
            case 6 -> 100;
            default -> 0;
        };
    }
}
