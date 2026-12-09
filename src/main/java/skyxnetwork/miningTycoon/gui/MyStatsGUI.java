package skyxnetwork.miningTycoon.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.utils.ItemBuilder;

import java.util.List;

/**
 * One-page Java overview of progression, economy, equipment, forge, pet,
 * mastery, collection and activity stats.
 */
public class MyStatsGUI implements Listener {

    private static final String TITLE = "§dMy Stats";
    private static final int[] SLOTS = {19, 21, 23, 25, 28, 30, 32, 34};
    private static final int CLOSE_SLOT = 49;

    private final MiningTycoon plugin;

    public MyStatsGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 54, TITLE);
        fill(inventory);

        inventory.setItem(4, playerHead(player));

        int index = 0;
        inventory.setItem(SLOTS[index++], card("Progression", "§e", Material.EXPERIENCE_BOTTLE,
                plugin.getPlayerStatsService().progression(player)));
        inventory.setItem(SLOTS[index++], card("Economy", "§6", Material.GOLD_INGOT,
                plugin.getPlayerStatsService().economy(player)));
        inventory.setItem(SLOTS[index++], card("Pickaxe", "§d", Material.DIAMOND_PICKAXE,
                plugin.getPlayerStatsService().pickaxe(player)));
        inventory.setItem(SLOTS[index++], card("Armor Set", "§b", Material.IRON_CHESTPLATE,
                plugin.getPlayerStatsService().armor(player)));
        inventory.setItem(SLOTS[index++], card("Rebirth Forge", "§5", Material.ECHO_SHARD,
                plugin.getPlayerStatsService().rebirth(player)));
        inventory.setItem(SLOTS[index++], card("Zentium Upgrades", "§f", Material.AMETHYST_SHARD,
                plugin.getPlayerStatsService().zentium(player)));
        inventory.setItem(SLOTS[index++], card("Pet", "§a", Material.BONE,
                plugin.getPlayerStatsService().pet(player)));
        inventory.setItem(SLOTS[index], card("Mastery & Collection", "§9", Material.NETHER_STAR,
                plugin.getPlayerStatsService().misc(player)));

        inventory.setItem(CLOSE_SLOT, new ItemBuilder(Material.BARRIER)
                .setName("§c§lClose")
                .build());
        player.openInventory(inventory);
    }

    private ItemStack playerHead(Player player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            try {
                meta.setPlayerProfile(player.getPlayerProfile());
            } catch (Exception ignored) {
                OfflinePlayer owner = Bukkit.getOfflinePlayer(player.getUniqueId());
                meta.setOwningPlayer(owner);
            }
            meta.setDisplayName("§d" + player.getName());
            meta.setLore(List.of(
                    "§7Level §e" + plugin.getPlayerDataManager().getPlayerData(player).getLevel(),
                    "§7Prestige §d" + plugin.getPlayerDataManager().getPlayerData(player).getPrestige(),
                    "§7Rebirth Cores §5" + plugin.getRebirthForgeManager().getCores(
                            plugin.getPlayerDataManager().getPlayerData(player)),
                    "",
                    "§7Your complete MiningTycoon overview."
            ));
            head.setItemMeta(meta);
        }
        return head;
    }

    private ItemStack card(String name, String color, Material icon, List<String> lore) {
        return new ItemBuilder(icon)
                .setName(color + "§l" + name)
                .setLore(lore)
                .build();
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
        if (event.getSlot() == CLOSE_SLOT) {
            player.closeInventory();
        }
    }

    private void fill(Inventory inventory) {
        ItemStack glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE)
                .setName("§7")
                .build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, glass);
        }
    }
}
