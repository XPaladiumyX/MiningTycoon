package skyxnetwork.miningTycoon.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.ItemBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Java mine-mastery browser. Bedrock players get the native form version.
 */
public class MineMasteryGUI implements Listener {

    private static final String PREFIX = "§8§lMine Mastery §7(";
    private static final int PAGE_SIZE = 28;
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final MiningTycoon plugin;

    public MineMasteryGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, int requestedPage) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int pages = 2;
        int page = Math.max(0, Math.min(pages - 1, requestedPage));
        Inventory inventory = Bukkit.createInventory(null, 54,
                PREFIX + (page + 1) + "/" + pages + ")");
        fill(inventory);

        int stars = plugin.getMineMasteryManager().getStars(data);
        inventory.setItem(4, new ItemBuilder(Material.NETHER_STAR)
                .setName("§b§lMine Mastery")
                .setLore("§7Stars: §e" + stars + "§7/§e" + plugin.getMineMasteryManager().getMaxStars(),
                        "§7Global bonus: §a+" + String.format("%.1f",
                                (plugin.getMineMasteryManager().getGlobalMultiplier(data) - 1) * 100) + "%",
                        "§7Mine every mine to earn stars")
                .build());

        int start = page * PAGE_SIZE + 1;
        int end = Math.min(40, start + PAGE_SIZE - 1);
        for (int zone = start; zone <= end; zone++) {
            int index = zone - start;
            inventory.setItem(SLOTS[index], mineItem(data, zone));
        }

        if (page > 0) {
            inventory.setItem(45, new ItemBuilder(Material.ARROW).setName("§a« Previous page").build());
        }
        inventory.setItem(49, new ItemBuilder(Material.BARRIER).setName("§c§lClose").build());
        if (page < pages - 1) {
            inventory.setItem(53, new ItemBuilder(Material.ARROW).setName("§aNext page »").build());
        }
        player.openInventory(inventory);
    }

    private ItemStack mineItem(PlayerData data, int zone) {
        int blocks = data.getMineBlocks(zone);
        int tier = plugin.getMineMasteryManager().getTier(data, zone);
        int maxTier = plugin.getMineMasteryManager().getMaxTier();
        int next = plugin.getMineMasteryManager().getNextThreshold(data, zone);
        Material icon = plugin.getCollectionLogManager().getMineIcon(zone);
        List<String> lore = new ArrayList<>();
        lore.add("§7Blocks mined: §e" + blocks);
        lore.add("§7Tier: §e" + tier + "§7/§e" + maxTier);
        lore.add(next > 0 ? "§7Next tier: §e" + next + " blocks" : "§a✔ Mastered");
        lore.add("");
        lore.add(tier >= maxTier ? "§aMaxed" : "§eMine this mine to progress");
        return new ItemBuilder(icon != null ? icon : Material.COAL_ORE)
                .setName("§b" + plugin.getCollectionLogManager().getMineName(zone))
                .setLore(lore)
                .build();
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        String title = event.getView().getTitle();
        if (!title.startsWith("§8§lMine Mastery")) {
            return;
        }
        event.setCancelled(true);
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) {
            return;
        }
        int page = parsePage(title);
        if (event.getSlot() == 45) {
            open(player, page - 1);
        } else if (event.getSlot() == 49) {
            player.closeInventory();
        } else if (event.getSlot() == 53) {
            open(player, page + 1);
        }
    }

    private int parsePage(String title) {
        try {
            String part = title.substring(title.lastIndexOf('(') + 1, title.lastIndexOf('/'));
            return Integer.parseInt(part.trim()) - 1;
        } catch (Exception ignored) {
            return 0;
        }
    }

    private void fill(Inventory inventory) {
        ItemStack glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setName("§7").build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, glass);
        }
    }
}
