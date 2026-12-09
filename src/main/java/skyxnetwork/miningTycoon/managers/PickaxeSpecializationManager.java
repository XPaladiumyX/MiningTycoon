package skyxnetwork.miningTycoon.managers;

import org.bukkit.Material;
import org.bukkit.entity.Player;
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
    private int fortuneLuckyTierBonus = 1;
    private int velocityHasteLevel = 1;
    private int velocityHasteProcBonus = 1;
    private double velocityHasteDurationMultiplier = 1.5;
    private double velocityBaseVeinChance = 10.0;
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
        fortuneLuckyTierBonus = Math.max(0, Math.min(5,
                plugin.getConfig().getInt("pickaxe-specialization.fortune-lucky-tier-bonus", 1)));
        velocityHasteLevel = Math.max(0, Math.min(4,
                plugin.getConfig().getInt("pickaxe-specialization.velocity-haste-level", 1)));
        velocityHasteProcBonus = Math.max(0, Math.min(3,
                plugin.getConfig().getInt("pickaxe-specialization.velocity-haste-proc-bonus", 1)));
        velocityHasteDurationMultiplier = Math.max(1.0,
                plugin.getConfig().getDouble(
                        "pickaxe-specialization.velocity-haste-duration-multiplier", 1.5));
        velocityBaseVeinChance = Math.max(0.0,
                plugin.getConfig().getDouble("pickaxe-specialization.velocity-base-vein-chance", 10.0));
        velocityVeinChance = Math.max(0.0,
                plugin.getConfig().getDouble("pickaxe-specialization.velocity-vein-chance", 15.0));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public List<Integer> getPickaxeSlots(Player player) {
        List<Integer> slots = new ArrayList<>();
        ItemStack[] contents = player.getInventory().getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack item = contents[slot];
            if (item != null && plugin.getItemManager().getPickaxeId(item) != null) {
                slots.add(slot);
            }
        }
        return slots;
    }

    public int getHeldPickaxeSlot(Player player) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (plugin.getItemManager().getPickaxeId(held) == null) {
            return -1;
        }
        int heldSlot = player.getInventory().getHeldItemSlot();
        ItemStack current = player.getInventory().getItem(heldSlot);
        if (current != null && plugin.getItemManager().getPickaxeId(current) != null) {
            return heldSlot;
        }
        for (int slot : getPickaxeSlots(player)) {
            ItemStack candidate = player.getInventory().getItem(slot);
            if (candidate != null && candidate.isSimilar(held)) {
                return slot;
            }
        }
        return -1;
    }

    public ItemStack getPickaxeAt(Player player, int slot) {
        if (slot < 0 || slot >= player.getInventory().getSize()) {
            return null;
        }
        ItemStack item = player.getInventory().getItem(slot);
        return item != null && plugin.getItemManager().getPickaxeId(item) != null ? item : null;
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

    public int getFortuneLuckyTierBonus() {
        return fortuneLuckyTierBonus;
    }

    public int getVelocityHasteProcBonus() {
        return velocityHasteProcBonus;
    }

    public double getVelocityHasteDurationMultiplier() {
        return velocityHasteDurationMultiplier;
    }

    public double getVelocityBaseVeinChance() {
        return velocityBaseVeinChance;
    }

    public boolean hasHasteEnchant(ItemStack item) {
        String pickaxeId = plugin.getItemManager().getPickaxeId(item);
        return pickaxeId != null && plugin.getItemManager().getPickaxeHasteLevel(pickaxeId) > 0;
    }

    /**
     * Velocity grants permanent Haste only when the pickaxe has no Haste
     * enchant. Pickaxes with Haste get stronger procs instead.
     */
    public int getPermanentHasteLevel(ItemStack item) {
        if (getType(item) != Type.VELOCITY || hasHasteEnchant(item)) {
            return 0;
        }
        return velocityHasteLevel;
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
                lore.add("§7Lucky Miner: §e+" + fortuneLuckyTierBonus + " tier"
                        + (fortuneLuckyTierBonus == 1 ? "" : "s"));
            } else if (hasHasteEnchant(item)) {
                lore.add("§7Haste procs: §b+" + velocityHasteProcBonus + " level"
                        + (velocityHasteProcBonus == 1 ? "" : "s"));
                lore.add("§7Haste duration: §b+" + percent(velocityHasteDurationMultiplier) + "%");
                lore.add("§7VeinMiner: §b+" + NumberFormatter.format(velocityVeinChance) + "% chance");
            } else {
                lore.add("§7Haste " + roman(velocityHasteLevel) + " while held");
                lore.add("§7VeinMiner: §b+" + NumberFormatter.format(velocityVeinChance) + "% chance");
                lore.add("§7Base VeinMiner: §b+" + NumberFormatter.format(velocityBaseVeinChance) + "%");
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
