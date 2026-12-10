package skyxnetwork.miningTycoon.bedrock;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the DeluxeMenus shop/pets/armor pages and turns them into a native
 * Bedrock catalogue. Prices and item IDs stay in DeluxeMenus so the chest GUI
 * and the Bedrock forms cannot drift apart.
 */
public class BedrockShopService {

    public enum Kind {
        PICKAXE,
        PET,
        ARMOR
    }

    public enum PurchaseResult {
        SUCCESS,
        NO_MONEY,
        NO_PREVIOUS,
        UNAVAILABLE
    }

    public record Entry(String id, Kind kind, long price, String previousId, int slot) {
    }

    public record ArmorSet(String key, String name, List<Entry> pieces, long totalPrice) {
    }

    private static final List<String> PICKAXE_MENUS = List.of("shop.yml", "shop1.yml", "shop2.yml");
    private static final List<String> PET_MENUS = List.of("pets.yml", "pets1.yml", "pets2.yml");
    private static final List<String> ARMOR_MENUS =
            List.of("armor.yml", "armor2.yml", "armor3.yml", "armor4.yml");
    private static final Pattern GIVE_PATTERN = Pattern.compile(
            "\\[console\\]\\s+give(?:item|pet|armor)\\s+(\\S+)", Pattern.CASE_INSENSITIVE);

    private final MiningTycoon plugin;
    private final List<Entry> pickaxes = new ArrayList<>();
    private final List<Entry> pets = new ArrayList<>();
    private final List<ArmorSet> armorSets = new ArrayList<>();
    private final Map<String, Entry> pickaxeById = new LinkedHashMap<>();

    public BedrockShopService(MiningTycoon plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        pickaxes.clear();
        pets.clear();
        armorSets.clear();
        pickaxeById.clear();

        loadPickaxes();
        pets.addAll(readMenus(PET_MENUS, Kind.PET));
        loadArmorSets();

        plugin.getLogger().info("Loaded Bedrock shop catalogue: "
                + pickaxes.size() + " pickaxes, " + pets.size() + " pets, "
                + armorSets.size() + " armor sets");
    }

    public List<Entry> pickaxes() {
        return List.copyOf(pickaxes);
    }

    public List<Entry> pets() {
        return List.copyOf(pets);
    }

    public List<ArmorSet> armorSets() {
        return List.copyOf(armorSets);
    }

    public Entry pickaxe(String id) {
        return pickaxeById.get(id);
    }

    public ItemStack item(Entry entry) {
        if (entry == null) {
            return null;
        }
        return switch (entry.kind()) {
            case PICKAXE -> plugin.getItemManager().getPickaxe(entry.id());
            case PET -> plugin.getItemManager().getPet(entry.id());
            case ARMOR -> plugin.getItemManager().getArmor(entry.id());
        };
    }

    public String displayName(Entry entry) {
        ItemStack item = item(entry);
        if (item != null) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.hasDisplayName()) {
                return meta.getDisplayName();
            }
        }
        return entry.id();
    }

    public List<String> lore(Entry entry) {
        ItemStack item = item(entry);
        if (item == null) {
            return List.of();
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || meta.getLore() == null) {
            return List.of();
        }
        return List.copyOf(meta.getLore());
    }

    public String icon(Entry entry) {
        if (entry == null) {
            return "textures/items/paper";
        }
        if (entry.kind() == Kind.PET) {
            return "textures/items/bone";
        }
        ItemStack item = item(entry);
        Material material = item == null ? Material.PAPER : item.getType();
        return materialIcon(material);
    }

    public String armorSetIcon(ArmorSet set) {
        if (set == null || set.pieces().isEmpty()) {
            return "textures/items/iron_chestplate";
        }
        return icon(set.pieces().get(0));
    }

    public String armorPieceLabel(Entry entry) {
        if (entry == null) {
            return "Piece";
        }
        if (entry.slot() < 9) {
            return "Chestplate";
        }
        if (entry.slot() < 18) {
            return "Leggings";
        }
        return "Boots";
    }

    private String armorSetName(List<Entry> pieces) {
        if (pieces == null || pieces.isEmpty()) {
            return "Armor Set";
        }
        String name = displayName(pieces.get(0));
        if (name.endsWith(" Chestplate")) {
            name = name.substring(0, name.length() - " Chestplate".length());
        }
        return name;
    }

    public PurchaseResult purchase(Player player, Entry entry) {
        if (entry == null) {
            return PurchaseResult.UNAVAILABLE;
        }

        if (entry.price() > 0) {
            if (!plugin.getEconomyManager().isEnabled()) {
                return PurchaseResult.UNAVAILABLE;
            }
            if (plugin.getEconomyManager().getBalance(player) < entry.price()) {
                return PurchaseResult.NO_MONEY;
            }
        }

        if (entry.previousId() != null && !hasPickaxe(player, entry.previousId())) {
            return PurchaseResult.NO_PREVIOUS;
        }

        ItemStack reward = item(entry);
        if (reward == null) {
            return PurchaseResult.UNAVAILABLE;
        }

        if (entry.price() > 0
                && !plugin.getEconomyManager().takeMoney(player, entry.price())) {
            return PurchaseResult.NO_MONEY;
        }

        if (entry.previousId() != null) {
            removePickaxe(player, entry.previousId());
        }

        Map<Integer, ItemStack> leftover = player.getInventory().addItem(reward);
        for (ItemStack drop : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
        plugin.getCollectionLogManager().scanInventory(player);
        return PurchaseResult.SUCCESS;
    }

    public String formatPrice(long price) {
        return NumberFormatter.format(price) + " coins";
    }

    public String balance(Player player) {
        return NumberFormatter.format(plugin.getEconomyManager().getBalance(player)) + " coins";
    }

    public String previousName(String previousId) {
        Entry previous = pickaxeById.get(previousId);
        return previous == null ? previousId : displayName(previous);
    }

    public boolean hasPickaxe(Player player, String id) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && id.equals(plugin.getItemManager().getPickaxeId(item))) {
                return true;
            }
        }
        return false;
    }

    private void removePickaxe(Player player, String id) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack item = contents[slot];
            if (item == null || !id.equals(plugin.getItemManager().getPickaxeId(item))) {
                continue;
            }
            if (item.getAmount() > 1) {
                item.setAmount(item.getAmount() - 1);
                player.getInventory().setItem(slot, item);
            } else {
                player.getInventory().setItem(slot, new ItemStack(Material.AIR));
            }
            return;
        }
    }

    private void loadPickaxes() {
        List<Entry> raw = readMenus(PICKAXE_MENUS, Kind.PICKAXE);
        Set<String> seen = new HashSet<>();
        String previousId = null;
        for (Entry entry : raw) {
            if (!seen.add(entry.id())) {
                continue;
            }
            Entry withPrevious = new Entry(entry.id(), entry.kind(), entry.price(),
                    previousId, entry.slot());
            pickaxes.add(withPrevious);
            pickaxeById.put(withPrevious.id(), withPrevious);
            previousId = withPrevious.id();
        }
    }

    private void loadArmorSets() {
        for (String menu : ARMOR_MENUS) {
            List<Entry> entries = readMenu(menu, Kind.ARMOR);
            Map<Integer, List<Entry>> columns = new LinkedHashMap<>();
            for (Entry entry : entries) {
                columns.computeIfAbsent(entry.slot() % 9, ignored -> new ArrayList<>())
                        .add(entry);
            }
            for (Map.Entry<Integer, List<Entry>> column : columns.entrySet()) {
                List<Entry> pieces = new ArrayList<>(column.getValue());
                pieces.sort(Comparator.comparingInt(Entry::slot));
                if (pieces.isEmpty()) {
                    continue;
                }
                long total = pieces.stream().mapToLong(Entry::price).sum();
                String key = menu + ":" + column.getKey();
                armorSets.add(new ArmorSet(key, armorSetName(pieces),
                        List.copyOf(pieces), total));
            }
        }
    }

    private List<Entry> readMenus(List<String> menus, Kind kind) {
        List<Entry> entries = new ArrayList<>();
        for (String menu : menus) {
            entries.addAll(readMenu(menu, kind));
        }
        return entries;
    }

    private List<Entry> readMenu(String filename, Kind kind) {
        File file = new File(plugin.getDataFolder().getParentFile(),
                "DeluxeMenus/gui_menus/" + filename);
        if (!file.isFile()) {
            return List.of();
        }

        List<Entry> entries = new ArrayList<>();
        try {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
            ConfigurationSection items = config.getConfigurationSection("items");
            if (items == null) {
                return List.of();
            }
            for (String key : items.getKeys(false)) {
                ConfigurationSection item = items.getConfigurationSection(key);
                if (item == null) {
                    continue;
                }
                String id = null;
                for (String command : item.getStringList("left_click_commands")) {
                    Matcher matcher = GIVE_PATTERN.matcher(command);
                    if (matcher.find()) {
                        id = matcher.group(1);
                        break;
                    }
                }
                if (id == null) {
                    continue;
                }
                long price = 0L;
                ConfigurationSection requirements = item.getConfigurationSection(
                        "left_click_requirement.requirements");
                if (requirements != null) {
                    for (String requirementKey : requirements.getKeys(false)) {
                        ConfigurationSection requirement =
                                requirements.getConfigurationSection(requirementKey);
                        if (requirement != null
                                && "has money".equalsIgnoreCase(requirement.getString("type"))) {
                            price = Math.max(0L, requirement.getLong("amount", 0L));
                        }
                    }
                }
                entries.add(new Entry(id, kind, price, null, item.getInt("slot", 0)));
            }
            entries.sort(Comparator.comparingInt(Entry::slot));
        } catch (Exception exception) {
            plugin.getLogger().warning("Could not read Bedrock shop menu " + filename
                    + ": " + exception.getMessage());
            return List.of();
        }
        return entries;
    }

    private String materialIcon(Material material) {
        return switch (material) {
            case WOODEN_PICKAXE -> "textures/items/wood_pickaxe";
            case STONE_PICKAXE -> "textures/items/stone_pickaxe";
            case IRON_PICKAXE -> "textures/items/iron_pickaxe";
            case GOLDEN_PICKAXE -> "textures/items/gold_pickaxe";
            case DIAMOND_PICKAXE -> "textures/items/diamond_pickaxe";
            case NETHERITE_PICKAXE -> "textures/items/netherite_pickaxe";
            case LEATHER_CHESTPLATE -> "textures/items/leather_chestplate";
            case LEATHER_LEGGINGS -> "textures/items/leather_leggings";
            case LEATHER_BOOTS -> "textures/items/leather_boots";
            case CHAINMAIL_CHESTPLATE -> "textures/items/chainmail_chestplate";
            case CHAINMAIL_LEGGINGS -> "textures/items/chainmail_leggings";
            case CHAINMAIL_BOOTS -> "textures/items/chainmail_boots";
            case IRON_CHESTPLATE -> "textures/items/iron_chestplate";
            case IRON_LEGGINGS -> "textures/items/iron_leggings";
            case IRON_BOOTS -> "textures/items/iron_boots";
            case GOLDEN_CHESTPLATE -> "textures/items/gold_chestplate";
            case GOLDEN_LEGGINGS -> "textures/items/gold_leggings";
            case GOLDEN_BOOTS -> "textures/items/gold_boots";
            case DIAMOND_CHESTPLATE -> "textures/items/diamond_chestplate";
            case DIAMOND_LEGGINGS -> "textures/items/diamond_leggings";
            case DIAMOND_BOOTS -> "textures/items/diamond_boots";
            case NETHERITE_CHESTPLATE -> "textures/items/netherite_chestplate";
            case NETHERITE_LEGGINGS -> "textures/items/netherite_leggings";
            case NETHERITE_BOOTS -> "textures/items/netherite_boots";
            case PLAYER_HEAD -> "textures/items/bone";
            default -> "textures/items/paper";
        };
    }
}
