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
import skyxnetwork.miningTycoon.managers.LeaderboardService;
import skyxnetwork.miningTycoon.utils.ItemBuilder;

import java.util.List;

/**
 * Java leaderboard browser with category selection and player-head entries.
 */
public class LeaderboardGUI implements Listener {

    private static final String MAIN_TITLE = "§8§lLeaderboards";
    private static final String PREFIX = "§8§lLeaderboard: ";

    private final MiningTycoon plugin;

    public LeaderboardGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 36, MAIN_TITLE);
        fill(inventory);

        inventory.setItem(4, new ItemBuilder(Material.BOOK)
                .setName("§6§lTop 10 Leaderboards")
                .setLore("§7Choose a category", "§7Each page shows the top 10 players")
                .build());

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19};
        LeaderboardService.Type[] types = LeaderboardService.Type.values();
        for (int i = 0; i < types.length && i < slots.length; i++) {
            LeaderboardService.Type type = types[i];
            int rank = plugin.getLeaderboardService().rank(type, player.getUniqueId());
            inventory.setItem(slots[i], new ItemBuilder(type.icon())
                    .setName("§6§l" + type.label())
                    .setLore("§7View the top 10 players",
                            "§7Your rank: " + (rank > 0 ? "§e#" + rank : "§8Unranked"),
                            "",
                            "§eClick to open")
                    .build());
        }

        inventory.setItem(31, new ItemBuilder(Material.BARRIER).setName("§c§lClose").build());
        player.openInventory(inventory);
    }

    private void openType(Player player, LeaderboardService.Type type) {
        Inventory inventory = Bukkit.createInventory(null, 54, PREFIX + type.label() + " §7Top 10");
        fill(inventory);

        int rank = plugin.getLeaderboardService().rank(type, player.getUniqueId());
        inventory.setItem(4, new ItemBuilder(type.icon())
                .setName("§6§l" + type.label())
                .setLore("§7Top 10 players",
                        "§7Your rank: " + (rank > 0 ? "§e#" + rank : "§8Unranked"))
                .build());

        List<LeaderboardService.Entry> entries = plugin.getLeaderboardService().top(type, 10);
        if (entries.isEmpty()) {
            inventory.setItem(22, new ItemBuilder(Material.PAPER)
                    .setName("§7No entries yet")
                    .build());
        } else {
            for (int i = 0; i < entries.size(); i++) {
                inventory.setItem(10 + i, playerHead(entries.get(i), i + 1));
            }
        }

        inventory.setItem(49, new ItemBuilder(Material.ARROW).setName("§a« Back").build());
        inventory.setItem(53, new ItemBuilder(Material.BARRIER).setName("§c§lClose").build());
        player.openInventory(inventory);
    }

    private ItemStack playerHead(LeaderboardService.Entry entry, int rank) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            OfflinePlayer owner = Bukkit.getOfflinePlayer(entry.uuid());
            meta.setOwningPlayer(owner);
            meta.setDisplayName(rankColor(rank) + "#" + rank + " §f" + entry.name());
            meta.setLore(List.of("§7" + entry.value()));
            head.setItemMeta(meta);
        }
        return head;
    }

    private String rankColor(int rank) {
        return switch (rank) {
            case 1 -> "§6§l";
            case 2 -> "§7§l";
            case 3 -> "§c§l";
            default -> "§e";
        };
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        String title = event.getView().getTitle();
        if (!title.startsWith("§8§lLeaderboard")) {
            return;
        }
        event.setCancelled(true);
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) {
            return;
        }

        if (title.equals(MAIN_TITLE)) {
            int[] slots = {10, 11, 12, 13, 14, 15, 16, 19};
            LeaderboardService.Type[] types = LeaderboardService.Type.values();
            for (int i = 0; i < slots.length && i < types.length; i++) {
                if (event.getSlot() == slots[i]) {
                    openType(player, types[i]);
                    return;
                }
            }
            if (event.getSlot() == 31) {
                player.closeInventory();
            }
            return;
        }

        if (event.getSlot() == 49) {
            openMain(player);
        } else if (event.getSlot() == 53) {
            player.closeInventory();
        }
    }

    private void fill(Inventory inventory) {
        ItemStack glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setName("§7").build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, glass);
        }
    }
}
