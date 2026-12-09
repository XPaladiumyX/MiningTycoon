package skyxnetwork.miningTycoon.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.utils.ItemBuilder;

/**
 * Chest-menu fallback used on Java servers (or when DeluxeMenus is absent).
 * Bedrock players normally get the native Cumulus form instead.
 */
public class NativeMenuGUI implements Listener {

    private static final String TITLE = "§8MiningTycoon";

    private final MiningTycoon plugin;

    public NativeMenuGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 54, TITLE);

        inventory.setItem(10, new ItemBuilder(Material.BOOK)
                .setName("&b&lLevel Stats")
                .setLore("&7Level, EXP and progress", "&eClick to view")
                .build());
        inventory.setItem(11, new ItemBuilder(Material.BOOK)
                .setName("&3My Stats")
                .setLore("&7See all your progression and bonuses", "&eClick to open")
                .build());
        inventory.setItem(12, new ItemBuilder(Material.ENDER_EYE)
                .setName("&e&lFast Travel")
                .setLore("&7Travel between mines", "&eClick to open")
                .build());
        inventory.setItem(14, new ItemBuilder(Material.CHEST)
                .setName("&6&lShop")
                .setLore("&7Pickaxes and upgrades", "&eClick to open")
                .build());
        inventory.setItem(16, new ItemBuilder(Material.BONE)
                .setName("&d&lPets")
                .setLore("&7Pet shop", "&eClick to open")
                .build());
        inventory.setItem(20, new ItemBuilder(Material.LEATHER_CHESTPLATE)
                .setName("&a&lArmor")
                .setLore("&7Armor shop", "&eClick to open")
                .build());
        inventory.setItem(22, new ItemBuilder(Material.NETHER_STAR)
                .setName("&5&lPrestige")
                .setLore("&7View rebirth information", "&eClick to open")
                .build());
        inventory.setItem(24, new ItemBuilder(Material.COMPARATOR)
                .setName("&e&lSettings")
                .setLore("&7Toggle drop messages", "&eClick to change")
                .build());
        inventory.setItem(25, new ItemBuilder(Material.DIAMOND_PICKAXE)
                .setName("&b&lMine Mastery")
                .setLore("&7Master every mine", "&eClick to open")
                .build());
        inventory.setItem(26, new ItemBuilder(Material.KNOWLEDGE_BOOK)
                .setName("&d&lCollection Log")
                .setLore("&7Mines, pickaxes, armor and pets", "&eClick to open")
                .build());
        inventory.setItem(27, new ItemBuilder(Material.PAPER)
                .setName("&b&lDaily Contracts")
                .setLore("&7Complete 3 daily objectives", "&eClick to open")
                .build());
        inventory.setItem(29, new ItemBuilder(Material.BONE)
                .setName("&d&lPet Levels")
                .setLore("&7Level up and evolve your pets", "&eClick to open")
                .build());
        inventory.setItem(28, new ItemBuilder(Material.PAPER)
                .setName("&6&lLeaderboards")
                .setLore("&7Levels, prestige, rebirth, AFK, money", "&eClick to view")
                .build());
        inventory.setItem(30, new ItemBuilder(Material.KNOWLEDGE_BOOK)
                .setName("&b&lHelp")
                .setLore("&7Command list", "&eClick to view")
                .build());
        inventory.setItem(31, new ItemBuilder(Material.DIAMOND_PICKAXE)
                .setName("&d&lPickaxe Workshop")
                .setLore("&7Choose Fortune or Velocity", "&eClick to open")
                .build());
        inventory.setItem(32, new ItemBuilder(Material.COMPASS)
                .setName("&e&lLobby")
                .setLore("&7Return to the lobby", "&eClick to travel")
                .build());
        inventory.setItem(33, new ItemBuilder(Material.AMETHYST_SHARD)
                .setName("&dZentium Shop")
                .setLore("&7Spend Zentium on permanent upgrades", "&eClick to open")
                .build());
        inventory.setItem(35, new ItemBuilder(Material.NETHERITE_INGOT)
                .setName("&4&lRebirth Forge")
                .setLore("&7Craft endgame gear from fragments", "&eClick to open")
                .build());
        inventory.setItem(34, new ItemBuilder(Material.PURPLE_DYE)
                .setName("&d&lPlayer Visibility")
                .setLore("&7Toggle other players", "&eClick to change")
                .build());
        inventory.setItem(49, new ItemBuilder(Material.BARRIER)
                .setName("&c&lClose")
                .build());

        player.openInventory(inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!event.getView().getTitle().equals(TITLE)) {
            return;
        }
        event.setCancelled(true);

        switch (event.getSlot()) {
            case 10 -> closeAndRun(player, "level");
            case 11 -> closeAndRun(player, "mystats");
            case 12 -> closeAndRun(player, "fasttp");
            case 14 -> closeAndRun(player, "mtshop");
            case 16 -> closeAndRun(player, "mtpets");
            case 20 -> closeAndRun(player, "mtarmor");
            case 22 -> closeAndRun(player, "prestige");
            case 24 -> {
                closeAndRun(player, "droptoggle");
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (player.isOnline()) {
                        open(player);
                    }
                });
            }
            case 25 -> closeAndRun(player, "mastery");
            case 26 -> closeAndRun(player, "collection");
            case 27 -> closeAndRun(player, "contracts");
            case 28 -> closeAndRun(player, "leaderboard");
            case 29 -> closeAndRun(player, "petlevels");
            case 30 -> closeAndRun(player, "index");
            case 31 -> closeAndRun(player, "specialize");
            case 32 -> closeAndRun(player, "lobby");
            case 33 -> closeAndRun(player, "zshop");
            case 34 -> closeAndRun(player, "playerhide");
            case 35 -> closeAndRun(player, "reforge");
            case 49 -> player.closeInventory();
            default -> {
                // Decorative slot.
            }
        }
    }

    private void closeAndRun(Player player, String command) {
        player.closeInventory();
        player.performCommand(command);
    }
}
