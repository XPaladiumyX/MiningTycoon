package skyxnetwork.miningTycoon.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.managers.CollectionLogManager;
import skyxnetwork.miningTycoon.utils.ItemBuilder;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * Java chest-menu UI for the collection log. Bedrock players get the native
 * form equivalent through BedrockFormService.
 */
public class CollectionLogGUI implements Listener {

    private static final String MAIN_TITLE = "§8§lCollection Log";
    private static final String PREFIX = "§8§lCollection: ";
    private static final int PAGE_SIZE = 28;
    private static final int[] LAYOUT = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final MiningTycoon plugin;

    public CollectionLogGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        plugin.getCollectionLogManager().scanInventory(player);
        CollectionLogManager.Progress progress = plugin.getCollectionLogManager().getProgress(player);
        Inventory inventory = Bukkit.createInventory(null, 27, MAIN_TITLE);
        fill(inventory);

        inventory.setItem(10, categoryItem(Material.DIAMOND_ORE, "§b§lMines",
                "§7Discover all 40 mines",
                "§e" + progress.mines() + "§7/§e" + progress.minesTotal() + " discovered"));
        inventory.setItem(12, categoryItem(Material.DIAMOND_PICKAXE, "§6§lPickaxes",
                "§7Collect the pickaxes",
                "§e" + progress.pickaxes() + "§7/§e" + progress.pickaxesTotal() + " discovered"));
        inventory.setItem(14, categoryItem(Material.LEATHER_CHESTPLATE, "§a§lArmor Sets",
                "§7Complete the 35 sets",
                "§e" + progress.armorSets() + "§7/§e" + progress.armorSetsTotal() + " complete sets",
                "§7Pieces: §e" + progress.armorPieces() + "§7/§e" + progress.armorPiecesTotal()));
        inventory.setItem(16, categoryItem(Material.BONE, "§d§lPets",
                "§7Collect the pets",
                "§e" + progress.pets() + "§7/§e" + progress.petsTotal() + " discovered"));
        inventory.setItem(22, new ItemBuilder(Material.BARRIER).setName("§c§lClose").build());

        player.openInventory(inventory);
    }

    private void openCategory(Player player, Category category, int requestedPage) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        CollectionLogManager manager = plugin.getCollectionLogManager();
        int total = category.size(plugin);
        int pages = Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
        int page = Math.max(0, Math.min(pages - 1, requestedPage));
        String title = PREFIX + category.label + " §7(" + (page + 1) + "/" + pages + ")";
        Inventory inventory = Bukkit.createInventory(null, 54, title);
        fill(inventory);

        int start = page * PAGE_SIZE;
        int end = Math.min(total, start + PAGE_SIZE);
        for (int index = start; index < end; index++) {
            int slot = LAYOUT[index - start];
            ItemStack icon = category.icon(plugin, manager, data, index);
            if (icon != null) {
                inventory.setItem(slot, icon);
            }
        }

        if (page > 0) {
            inventory.setItem(45, new ItemBuilder(Material.ARROW).setName("§a« Previous page").build());
        }
        inventory.setItem(49, new ItemBuilder(Material.BARRIER).setName("§c§lBack").build());
        if (page < pages - 1) {
            inventory.setItem(53, new ItemBuilder(Material.ARROW).setName("§aNext page »").build());
        }

        player.openInventory(inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        String title = event.getView().getTitle();
        if (!title.startsWith("§8§lCollection")) {
            return;
        }
        event.setCancelled(true);
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) {
            return;
        }

        if (title.equals(MAIN_TITLE)) {
            switch (event.getSlot()) {
                case 10 -> openCategory(player, Category.MINES, 0);
                case 12 -> openCategory(player, Category.PICKAXES, 0);
                case 14 -> openCategory(player, Category.ARMOR, 0);
                case 16 -> openCategory(player, Category.PETS, 0);
                case 22 -> player.closeInventory();
                default -> {
                }
            }
            return;
        }

        String rest = title.substring(PREFIX.length());
        String categoryName = rest.split(" §7\\(")[0];
        Category category = Category.fromLabel(categoryName);
        if (category == null) {
            return;
        }
        int page = parsePage(rest);
        if (event.getSlot() == 45) {
            openCategory(player, category, page - 1);
        } else if (event.getSlot() == 49) {
            openMain(player);
        } else if (event.getSlot() == 53) {
            openCategory(player, category, page + 1);
        }
    }

    private int parsePage(String title) {
        try {
            String pagePart = title.substring(title.lastIndexOf('(') + 1, title.lastIndexOf('/'));
            return Integer.parseInt(pagePart.trim()) - 1;
        } catch (Exception ignored) {
            return 0;
        }
    }

    private ItemStack categoryItem(Material material, String name, String... lore) {
        return new ItemBuilder(material).setName(name).setLore(lore).build();
    }

    private void fill(Inventory inventory) {
        ItemStack glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setName("§7").build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, glass);
        }
    }

    private static ItemStack decorate(ItemStack icon, String name, List<String> lore) {
        ItemStack item = icon != null ? icon.clone() : new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public enum Category {
        MINES("Mines") {
            @Override
            int size(MiningTycoon plugin) {
                return 40;
            }

            @Override
            ItemStack icon(MiningTycoon plugin, CollectionLogManager manager, PlayerData data, int index) {
                int zone = index + 1;
                boolean found = manager.isMineDiscovered(data, zone);
                Material material = manager.getMineIcon(zone);
                List<String> lore = new ArrayList<>();
                lore.add("§7Mine: §e" + manager.getMineName(zone));
                lore.add("");
                lore.add(found ? "§a✔ Discovered" : "§c✖ Not discovered");
                return new ItemBuilder(material != null ? material : Material.COAL_ORE)
                        .setName((found ? "§a✔ " : "§c✖ ") + manager.getMineName(zone))
                        .setLore(lore)
                        .build();
            }
        },
        PICKAXES("Pickaxes") {
            @Override
            int size(MiningTycoon plugin) {
                return plugin.getItemManager().getAllPickaxeIds().size();
            }

            @Override
            ItemStack icon(MiningTycoon plugin, CollectionLogManager manager, PlayerData data, int index) {
                String id = new ArrayList<>(plugin.getItemManager().getAllPickaxeIds()).get(index);
                boolean found = manager.isPickaxeDiscovered(data, id);
                ItemStack item = plugin.getItemManager().getPickaxe(id);
                List<String> lore = new ArrayList<>();
                lore.add("§7ID: §e" + id);
                lore.add("");
                lore.add(found ? "§a✔ Discovered" : "§c✖ Not discovered");
                String name = (found ? "§a✔ " : "§c✖ ") + manager.prettyItemName(item);
                return decorate(item != null ? item : new ItemStack(Material.DIAMOND_PICKAXE), name, lore);
            }
        },
        ARMOR("Armor Sets") {
            @Override
            int size(MiningTycoon plugin) {
                return plugin.getCollectionLogManager().getArmorSets().size();
            }

            @Override
            ItemStack icon(MiningTycoon plugin, CollectionLogManager manager, PlayerData data, int index) {
                CollectionLogManager.ArmorSet set = manager.getArmorSets().get(index);
                boolean complete = set.isComplete(data);
                int owned = set.owned(data);
                ItemStack icon = set.pieces().isEmpty() ? new ItemStack(Material.LEATHER_CHESTPLATE)
                        : plugin.getItemManager().getArmor(set.pieces().get(0));
                List<String> lore = new ArrayList<>();
                lore.add("§7Pieces: §e" + owned + "§7/§e" + set.pieces().size());
                lore.add("§7Leather color: §f" + set.color());
                lore.add("");
                lore.add(complete ? "§a✔ Complete set" : "§c✖ Incomplete set");
                return decorate(icon != null ? icon : new ItemStack(Material.LEATHER_CHESTPLATE),
                        (complete ? "§a✔ " : "§c✖ ") + set.name(), lore);
            }
        },
        PETS("Pets") {
            @Override
            int size(MiningTycoon plugin) {
                return plugin.getItemManager().getAllPetIds().size();
            }

            @Override
            ItemStack icon(MiningTycoon plugin, CollectionLogManager manager, PlayerData data, int index) {
                String id = new ArrayList<>(plugin.getItemManager().getAllPetIds()).get(index);
                boolean found = manager.isPetDiscovered(data, id);
                ItemStack item = plugin.getItemManager().getPet(id);
                List<String> lore = new ArrayList<>();
                lore.add("§7ID: §e" + id);
                lore.add("");
                lore.add(found ? "§a✔ Discovered" : "§c✖ Not discovered");
                if (found) {
                    int level = plugin.getPetLevelManager().getLevel(data, id);
                    lore.add("§7Level: §e" + level + "§7/§e"
                            + plugin.getPetLevelManager().getMaxLevel());
                    lore.add("§7Stage: §d" + plugin.getPetLevelManager().getStageName(
                            plugin.getPetLevelManager().getStage(level)));
                    lore.add("§7Bonus: §3+" + NumberFormatter.format(
                            plugin.getPetLevelManager().getExpBonus(data, id)) + "✦ §8| §6+"
                            + NumberFormatter.format(
                            plugin.getPetLevelManager().getMoneyBonus(data, id)) + "⛁");
                }
                String name = (found ? "§a✔ " : "§c✖ ") + manager.prettyItemName(item);
                return decorate(item != null ? item : new ItemStack(Material.BONE), name, lore);
            }
        };

        private final String label;

        Category(String label) {
            this.label = label;
        }

        abstract int size(MiningTycoon plugin);

        abstract ItemStack icon(MiningTycoon plugin, CollectionLogManager manager, PlayerData data, int index);

        static Category fromLabel(String label) {
            for (Category category : values()) {
                if (category.label.equalsIgnoreCase(label)) {
                    return category;
                }
            }
            return null;
        }
    }
}
