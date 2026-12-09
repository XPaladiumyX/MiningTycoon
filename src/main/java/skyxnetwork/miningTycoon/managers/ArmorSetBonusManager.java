package skyxnetwork.miningTycoon.managers;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Equipped armor set bonuses. Each set gets one of four roles based on its
 * position in the armor config: Fortune (EXP), Greed (coins), Haste or Lucky.
 * Bonuses are based on the equipped pieces, so trading armor keeps its value.
 */
public class ArmorSetBonusManager {

    public enum Archetype {
        FORTUNE,
        GREED,
        HASTE,
        LUCKY
    }

    public record Bonuses(
            double expMultiplier,
            double moneyMultiplier,
            int hasteLevel,
            double luckyChance,
            String setName,
            int pieces
    ) {
        public static final Bonuses NONE = new Bonuses(1.0, 1.0, 0, 0.0, "", 0);
    }

    private static final String LORE_MARKER = "§d§lSET BONUS";
    private static final String LORE_FOOTER = "§8§m             ";

    private final MiningTycoon plugin;
    private boolean enabled = true;
    private double fortuneTwo = 10.0;
    private double fortuneThree = 20.0;
    private double greedTwo = 10.0;
    private double greedThree = 20.0;
    private double luckyTwo = 5.0;
    private double luckyThree = 10.0;

    public ArmorSetBonusManager(MiningTycoon plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("armor-sets.enabled", true);
        fortuneTwo = Math.max(0.0, plugin.getConfig().getDouble("armor-sets.fortune-2", 10.0));
        fortuneThree = Math.max(0.0, plugin.getConfig().getDouble("armor-sets.fortune-3", 20.0));
        greedTwo = Math.max(0.0, plugin.getConfig().getDouble("armor-sets.greed-2", 10.0));
        greedThree = Math.max(0.0, plugin.getConfig().getDouble("armor-sets.greed-3", 20.0));
        luckyTwo = Math.max(0.0, plugin.getConfig().getDouble("armor-sets.lucky-2", 5.0));
        luckyThree = Math.max(0.0, plugin.getConfig().getDouble("armor-sets.lucky-3", 10.0));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Bonuses getBonuses(Player player) {
        if (!enabled || plugin.getCollectionLogManager() == null) {
            return Bonuses.NONE;
        }
        CollectionLogManager.ArmorSet set = bestSet(player);
        if (set == null) {
            return Bonuses.NONE;
        }
        int pieces = equippedCount(player, set);
        if (pieces < 2) {
            return Bonuses.NONE;
        }
        int index = setIndex(set);
        if (index < 0) {
            return Bonuses.NONE;
        }
        Archetype archetype = archetypeFor(index);
        return switch (archetype) {
            case FORTUNE -> new Bonuses(
                    1.0 + (pieces >= 3 ? fortuneThree : fortuneTwo) / 100.0,
                    1.0, 0, 0.0, set.name(), pieces);
            case GREED -> new Bonuses(
                    1.0, 1.0 + (pieces >= 3 ? greedThree : greedTwo) / 100.0,
                    0, 0.0, set.name(), pieces);
            case HASTE -> new Bonuses(
                    1.0, 1.0, pieces >= 3 ? 2 : 1, 0.0, set.name(), pieces);
            case LUCKY -> new Bonuses(
                    1.0, 1.0, 0,
                    pieces >= 3 ? luckyThree : luckyTwo, set.name(), pieces);
        };
    }

    public int getHasteLevel(Player player) {
        return getBonuses(player).hasteLevel();
    }

    public double getLuckyChance(Player player) {
        return getBonuses(player).luckyChance();
    }

    public int equippedCount(Player player, CollectionLogManager.ArmorSet set) {
        if (set == null) {
            return 0;
        }
        int count = 0;
        count += set.pieces().contains(plugin.getItemManager().getArmorId(
                player.getInventory().getChestplate())) ? 1 : 0;
        count += set.pieces().contains(plugin.getItemManager().getArmorId(
                player.getInventory().getLeggings())) ? 1 : 0;
        count += set.pieces().contains(plugin.getItemManager().getArmorId(
                player.getInventory().getBoots())) ? 1 : 0;
        return count;
    }

    private CollectionLogManager.ArmorSet bestSet(Player player) {
        Map<CollectionLogManager.ArmorSet, Integer> counts = new HashMap<>();
        addEquipped(counts, player.getInventory().getChestplate());
        addEquipped(counts, player.getInventory().getLeggings());
        addEquipped(counts, player.getInventory().getBoots());

        CollectionLogManager.ArmorSet best = null;
        int bestCount = 0;
        for (Map.Entry<CollectionLogManager.ArmorSet, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > bestCount) {
                best = entry.getKey();
                bestCount = entry.getValue();
            }
        }
        return bestCount >= 2 ? best : null;
    }

    private void addEquipped(Map<CollectionLogManager.ArmorSet, Integer> counts, ItemStack item) {
        String armorId = plugin.getItemManager().getArmorId(item);
        if (armorId == null) {
            return;
        }
        CollectionLogManager.ArmorSet set = plugin.getCollectionLogManager().getArmorSet(armorId);
        if (set != null) {
            counts.merge(set, 1, Integer::sum);
        }
    }

    private int setIndex(CollectionLogManager.ArmorSet set) {
        if (set == null || plugin.getCollectionLogManager() == null) {
            return -1;
        }
        return plugin.getCollectionLogManager().getArmorSets().indexOf(set);
    }

    public Archetype archetypeFor(int index) {
        return Archetype.values()[Math.floorMod(index, Archetype.values().length)];
    }

    public String describe(int index, int pieces) {
        Archetype archetype = archetypeFor(index);
        return switch (archetype) {
            case FORTUNE -> "+" + NumberFormatter.format(
                    pieces >= 3 ? fortuneThree : fortuneTwo) + "% EXP";
            case GREED -> "+" + NumberFormatter.format(
                    pieces >= 3 ? greedThree : greedTwo) + "% Coins";
            case HASTE -> pieces >= 3 ? "Haste II" : "Haste I";
            case LUCKY -> "+" + NumberFormatter.format(
                    pieces >= 3 ? luckyThree : luckyTwo) + "% Lucky Drop";
        };
    }

    public List<String> descriptionLines(int index) {
        List<String> lines = new ArrayList<>();
        lines.add("§72 pieces: §a" + describe(index, 2));
        lines.add("§73 pieces: §a" + describe(index, 3));
        return lines;
    }

    /**
     * Appends set bonus information to an armor piece. Rebuilds the block when
     * it already exists so config changes are reflected without duplicates.
     */
    public void applyLore(ItemStack item) {
        if (item == null || plugin.getCollectionLogManager() == null) {
            return;
        }
        String armorId = plugin.getItemManager().getArmorId(item);
        if (armorId == null) {
            return;
        }
        CollectionLogManager.ArmorSet set = plugin.getCollectionLogManager().getArmorSet(armorId);
        int index = setIndex(set);
        if (index < 0) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        int marker = -1;
        for (int i = 0; i < lore.size(); i++) {
            if (LORE_MARKER.equals(lore.get(i))) {
                marker = i;
                break;
            }
        }
        if (marker >= 0) {
            int end = -1;
            for (int i = marker + 1; i < lore.size(); i++) {
                if (LORE_FOOTER.equals(lore.get(i))) {
                    end = i;
                    break;
                }
            }
            if (end < 0) {
                end = lore.size() - 1;
            }
            int start = marker > 0 && (lore.get(marker - 1) == null || lore.get(marker - 1).isBlank())
                    ? marker - 1 : marker;
            lore.subList(start, end + 1).clear();
        }
        lore.add("");
        lore.add(LORE_MARKER);
        lore.addAll(descriptionLines(index));
        lore.add(LORE_FOOTER);
        meta.setLore(lore);
        item.setItemMeta(meta);
    }
}
