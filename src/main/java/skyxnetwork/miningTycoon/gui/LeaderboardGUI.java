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
 * Java leaderboard browser with category, pagination and player-head entries.
 */
public class LeaderboardGUI implements Listener {

    private static final String MAIN_TITLE = "§8§lLeaderboards";
    private static final String TYPE_PREFIX = "§8§l";
    private static final int PAGE_SIZE = 10;
    private static final int MAX_ENTRIES = 50;
    private static final int[] ENTRY_SLOTS = {11, 12, 13, 14, 15, 20, 21, 22, 23, 24};

    private final MiningTycoon plugin;

    public LeaderboardGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 36, MAIN_TITLE);
        fill(inventory);

        inventory.setItem(4, new ItemBuilder(Material.BOOK)
                .setName("§6§lTop Leaderboards")
                .setLore("§7Choose a category", "§7Each category has paginated top 50")
                .build());

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19};
        LeaderboardService.Type[] types = LeaderboardService.Type.values();
        for (int i = 0; i < types.length && i < slots.length; i++) {
            LeaderboardService.Type type = types[i];
            int rank = plugin.getLeaderboardService().rank(type, player.getUniqueId());
            inventory.setItem(slots[i], new ItemBuilder(type.icon())
                    .setName("§6§l" + type.label())
                    .setLore("§7View the top players",
                            "§7Your rank: " + (rank > 0 ? "§e#" + rank : "§8Unranked"),
                            "",
                            "§eClick to open")
                    .build());
        }

        inventory.setItem(31, new ItemBuilder(Material.BARRIER).setName("§c§lClose").build());
        player.openInventory(inventory);
    }

    private void openType(Player player, LeaderboardService.Type type, int requestedPage) {
        List<LeaderboardService.Entry> entries = plugin.getLeaderboardService().top(type, MAX_ENTRIES);
        int pages = Math.max(1, (int) Math.ceil(entries.size() / (double) PAGE_SIZE));
        int page = Math.max(0, Math.min(pages - 1, requestedPage));
        String title = TYPE_PREFIX + type.label() + " §7(" + (page + 1) + "/" + pages + ")";
        Inventory inventory = Bukkit.createInventory(null, 54, title);
        fill(inventory);

        int rank = plugin.getLeaderboardService().rank(type, player.getUniqueId());
        inventory.setItem(4, new ItemBuilder(type.icon())
                .setName("§6§l" + type.label())
                .setLore("§7Page " + (page + 1) + " of " + pages,
                        "§7Your rank: " + (rank > 0 ? "§e#" + rank : "§8Unranked"))
                .build());

        if (entries.isEmpty()) {
            inventory.setItem(22, new ItemBuilder(Material.PAPER)
                    .setName("§7No entries yet")
                    .build());
        } else {
            int start = page * PAGE_SIZE;
            int end = Math.min(entries.size(), start + PAGE_SIZE);
            for (int index = start; index < end; index++) {
                inventory.setItem(ENTRY_SLOTS[index - start], playerHead(entries.get(index), index + 1));
            }
        }

        if (page > 0) {
            inventory.setItem(45, new ItemBuilder(Material.ARROW).setName("§a« Previous page").build());
        }
        inventory.setItem(49, new ItemBuilder(Material.ARROW).setName("§a« Back").build());
        if (page < pages - 1) {
            inventory.setItem(53, new ItemBuilder(Material.ARROW).setName("§aNext page »").build());
        }

        player.openInventory(inventory);
    }

    private ItemStack playerHead(LeaderboardService.Entry entry, int rank) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            OfflinePlayer owner = Bukkit.getOfflinePlayer(entry.uuid());
            try {
                meta.setPlayerProfile(owner.getPlayerProfile());
            } catch (Exception ignored) {
                meta.setOwningPlayer(owner);
            }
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
        if (!isLeaderboardTitle(title)) {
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
                    openType(player, types[i], 0);
                    return;
                }
            }
            if (event.getSlot() == 31) {
                player.closeInventory();
            }
            return;
        }

        LeaderboardService.Type type = null;
        for (LeaderboardService.Type candidate : LeaderboardService.Type.values()) {
            if (title.startsWith(TYPE_PREFIX + candidate.label())) {
                type = candidate;
                break;
            }
        }
        if (type == null) {
            return;
        }
        int page = parsePage(title) - 1;
        if (event.getSlot() == 45) {
            openType(player, type, page - 1);
        } else if (event.getSlot() == 49) {
            openMain(player);
        } else if (event.getSlot() == 53) {
            openType(player, type, page + 1);
        }
    }

    private boolean isLeaderboardTitle(String title) {
        if (title.equals(MAIN_TITLE)) {
            return true;
        }
        for (LeaderboardService.Type type : LeaderboardService.Type.values()) {
            if (title.startsWith(TYPE_PREFIX + type.label())) {
                return true;
            }
        }
        return false;
    }

    private int parsePage(String title) {
        try {
            return Integer.parseInt(title.substring(title.lastIndexOf('(') + 1,
                    title.lastIndexOf('/')).trim());
        } catch (Exception ignored) {
            return 1;
        }
    }

    private void fill(Inventory inventory) {
        ItemStack glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setName("§7").build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, glass);
        }
    }
}
