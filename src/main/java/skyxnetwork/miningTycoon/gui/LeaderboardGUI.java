package skyxnetwork.miningTycoon.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.managers.LeaderboardService;
import skyxnetwork.miningTycoon.utils.ItemBuilder;

import java.util.List;

/**
 * Java leaderboard browser. Bedrock players get the equivalent native form.
 */
public class LeaderboardGUI implements Listener {

    private static final String MAIN_TITLE = "§8§lLeaderboards";
    private static final String PREFIX = "§8§lLeaderboard: ";

    private final MiningTycoon plugin;

    public LeaderboardGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 27, MAIN_TITLE);
        fill(inventory);
        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19};
        LeaderboardService.Type[] types = LeaderboardService.Type.values();
        for (int i = 0; i < types.length && i < slots.length; i++) {
            LeaderboardService.Type type = types[i];
            inventory.setItem(slots[i], new ItemBuilder(type.icon())
                    .setName("§6§l" + type.label())
                    .setLore("§7View the top 10", "§eClick to open")
                    .build());
        }
        inventory.setItem(22, new ItemBuilder(Material.BARRIER).setName("§c§lClose").build());
        player.openInventory(inventory);
    }

    private void openType(Player player, LeaderboardService.Type type) {
        Inventory inventory = Bukkit.createInventory(null, 27, PREFIX + type.label());
        fill(inventory);
        List<LeaderboardService.Entry> entries = plugin.getLeaderboardService().top(type, 10);
        if (entries.isEmpty()) {
            inventory.setItem(13, new ItemBuilder(Material.PAPER)
                    .setName("§7No entries yet")
                    .build());
        } else {
            for (int i = 0; i < entries.size(); i++) {
                LeaderboardService.Entry entry = entries.get(i);
                inventory.setItem(10 + i, new ItemBuilder(Material.PLAYER_HEAD)
                        .setName("§e#" + (i + 1) + " §f" + entry.name())
                        .setLore("§7" + entry.value())
                        .build());
            }
        }
        inventory.setItem(22, new ItemBuilder(Material.BARRIER).setName("§c§lBack").build());
        player.openInventory(inventory);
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
            if (event.getSlot() == 22) {
                player.closeInventory();
            }
            return;
        }
        if (event.getSlot() == 22) {
            openMain(player);
        }
    }

    private void fill(Inventory inventory) {
        var glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setName("§7").build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, glass);
        }
    }
}
