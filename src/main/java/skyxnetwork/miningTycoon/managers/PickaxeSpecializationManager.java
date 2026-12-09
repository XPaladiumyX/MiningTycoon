package skyxnetwork.miningTycoon.managers;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Per-pickaxe specialization. The chosen branch is stored on the pickaxe item
 * so it survives trading and auction storage.
 */
public class PickaxeSpecializationManager {

    public enum Type {
        NONE("None", Material.BARRIER),
        FORTUNE("Fortune", Material.GOLD_INGOT),
        VELOCITY("Velocity", Material.FEATHER);

        private final String label;
        private final Material icon;

        Type(String label, Material icon) {
            this.label = label;
            this.icon = icon;
        }

        public String label() {
            return label;
        }

        public Material icon() {
            return icon;
        }

        public static Type fromKey(String key) {
            if (key == null) {
                return NONE;
            }
            try {
                return valueOf(key.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                return NONE;
            }
        }
    }

    private static final String LORE_MARKER = "§d§lSPECIALIZATION";
    private static final String LORE_FOOTER = "§8§m             ";

    private final MiningTycoon plugin;
    private final NamespacedKey specializationKey;
    private boolean enabled = true;
    private double fortuneExpMultiplier = 1.10;
    private double fortuneCoinMultiplier = 1.30;
    private double fortuneLuckyChance = 10.0;
    private int velocityHasteLevel = 1;
    private double velocityVeinChance = 15.0;

    public PickaxeSpecializationManager(MiningTycoon plugin) {
        this.plugin = plugin;
        this.specializationKey = new NamespacedKey(plugin, "pickaxe_specialization");
        reload();
    }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("pickaxe-specialization.enabled", true);
        fortuneExpMultiplier = Math.max(1.0,
                plugin.getConfig().getDouble("pickaxe-specialization.fortune-exp-multiplier", 1.10));
        fortuneCoinMultiplier = Math.max(1.0,
                plugin.getConfig().getDouble("pickaxe-specialization.fortune-coin-multiplier", 1.30));
        fortuneLuckyChance = Math.max(0.0,
                plugin.getConfig().getDouble("pickaxe-specialization.fortune-lucky-chance", 10.0));
        velocityHasteLevel = Math.max(0, Math.min(4,
                plugin.getConfig().getInt("pickaxe-specialization.velocity-haste-level", 1)));
        velocityVeinChance = Math.max(0.0,
                plugin.getConfig().getDouble("pickaxe-specialization.velocity-vein-chance", 15.0));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Type getType(ItemStack item) {
        if (!enabled || item == null || !item.hasItemMeta() || item.getItemMeta() == null) {
            return Type.NONE;
        }
        String stored = item.getItemMeta().getPersistentDataContainer()
                .get(specializationKey, PersistentDataType.STRING);
        return Type.fromKey(stored);
    }

    public boolean setType(ItemStack item, Type type) {
        if (!enabled || item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        PersistentDataContainer container = meta.getPersistentDataContainer();
        if (type == null || type == Type.NONE) {
            container.remove(specializationKey);
        } else {
            container.set(specializationKey, PersistentDataType.STRING, type.name());
        }
        item.setItemMeta(meta);
        applyLore(item);
        return true;
    }

    public double getExpMultiplier(ItemStack item) {
        return getType(item) == Type.FORTUNE ? fortuneExpMultiplier : 1.0;
    }

    public double getCoinMultiplier(ItemStack item) {
        return getType(item) == Type.FORTUNE ? fortuneCoinMultiplier : 1.0;
    }

    public double getLuckyChance(ItemStack item) {
        return getType(item) == Type.FORTUNE ? fortuneLuckyChance : 0.0;
    }

    public int getHasteLevel(ItemStack item) {
        return getType(item) == Type.VELOCITY ? velocityHasteLevel : 0;
    }

    public double getVeinChance(ItemStack item) {
        return getType(item) == Type.VELOCITY ? velocityVeinChance : 0.0;
    }

    public double getFortuneExpPercent() {
        return (fortuneExpMultiplier - 1.0) * 100.0;
    }

    public double getFortuneCoinPercent() {
        return (fortuneCoinMultiplier - 1.0) * 100.0;
    }

    public double getFortuneLuckyChance() {
        return fortuneLuckyChance;
    }

    public int getVelocityHasteLevel() {
        return velocityHasteLevel;
    }

    public String getVelocityHasteName() {
        return roman(velocityHasteLevel);
    }

    public double getVelocityVeinChance() {
        return velocityVeinChance;
    }

    /**
     * Adds or removes the specialization block on a pickaxe lore.
     */
    public void applyLore(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return;
        }
        String pickaxeId = plugin.getItemManager().getPickaxeId(item);
        if (pickaxeId == null) {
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

        Type type = getType(item);
        if (type != Type.NONE) {
            lore.add("");
            lore.add(LORE_MARKER);
            lore.add("§d" + type.label());
            if (type == Type.FORTUNE) {
                lore.add("§7EXP: §a+" + percent(fortuneExpMultiplier) + "%");
                lore.add("§7Coins: §6+" + percent(fortuneCoinMultiplier) + "%");
                lore.add("§7Lucky Drop: §e+" + NumberFormatter.format(fortuneLuckyChance) + "% chance");
            } else {
                lore.add("§7Haste " + roman(velocityHasteLevel) + " while held");
                lore.add("§7VeinMiner: §b+" + NumberFormatter.format(velocityVeinChance) + "% chance");
            }
            lore.add(LORE_FOOTER);
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    private String percent(double multiplier) {
        return NumberFormatter.format((multiplier - 1.0) * 100.0);
    }

    private String roman(int value) {
        return switch (value) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            default -> String.valueOf(value);
        };
    }
}
