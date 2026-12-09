package skyxnetwork.miningTycoon.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.managers.ZentiumShopManager;
import skyxnetwork.miningTycoon.utils.ActionBarUtil;
import skyxnetwork.miningTycoon.utils.ItemBuilder;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * Permanent Zentium upgrades. The currency is earned through mining, rebirths
 * and community generators, so this is a recurring endgame sink.
 */
public class ZentiumShopGUI implements Listener {

    private static final String TITLE = "§dZentium Shop";
    private static final int[] SLOTS = {19, 21, 23, 25};
    private static final int INFO_SLOT = 40;
    private static final int CLOSE_SLOT = 49;

    private final MiningTycoon plugin;

    public ZentiumShopGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        ZentiumShopManager manager = plugin.getZentiumShopManager();
        Inventory inventory = Bukkit.createInventory(null, 54, TITLE);
        fill(inventory);

        inventory.setItem(4, new ItemBuilder(Material.AMETHYST_SHARD)
                .setName("§dZentium Shop")
                .setLore("§7Balance: §d" + NumberFormatter.format(manager.getBalance(player)) + " Zentium",
                        "§7Total earned: §d" + NumberFormatter.format(manager.getTotalEarned(data)),
                        "§7Permanent account upgrades")
                .build());

        ZentiumShopManager.Upgrade[] upgrades = ZentiumShopManager.Upgrade.values();
        for (int index = 0; index < upgrades.length && index < SLOTS.length; index++) {
            inventory.setItem(SLOTS[index], upgradeItem(data, manager, upgrades[index]));
        }

        inventory.setItem(INFO_SLOT, new ItemBuilder(Material.BOOK)
                .setName("§e§lHow it works")
                .setLore("§7Zentium is earned from mining,",
                        "§7rebirths and community generators.",
                        "",
                        "§7Upgrades are permanent and account-wide.")
                .build());
        inventory.setItem(CLOSE_SLOT, new ItemBuilder(Material.BARRIER)
                .setName("§c§lClose")
                .build());

        player.openInventory(inventory);
    }

    private ItemStack upgradeItem(PlayerData data, ZentiumShopManager manager,
                                  ZentiumShopManager.Upgrade upgrade) {
        int rank = manager.getRank(data, upgrade);
        int maxRank = upgrade.maxRank();
        double current = manager.getBonus(data, upgrade);
        double next = Math.min(maxRank, rank + 1) * upgrade.perRank();
        int cost = manager.getCost(data, upgrade);

        List<String> lore = new ArrayList<>();
        lore.add("§7" + upgrade.stat() + ": §e+" + NumberFormatter.format(current) + "%"
                + " §8(§7" + rank + "§8/§7" + maxRank + "§8)");
        if (rank >= maxRank) {
            lore.add("§aMaxed");
        } else {
            lore.add("§7Next: §e+" + NumberFormatter.format(next) + "%");
            lore.add("§7Cost: §d" + cost + " Zentium");
            lore.add("");
            lore.add("§eClick to buy");
        }
        return new ItemBuilder(upgrade.icon())
                .setName(upgrade.color() + "§l" + upgrade.label())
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
            return;
        }
        int index = -1;
        for (int i = 0; i < SLOTS.length; i++) {
            if (SLOTS[i] == event.getSlot()) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            return;
        }
        ZentiumShopManager.Upgrade[] upgrades = ZentiumShopManager.Upgrade.values();
        if (index >= upgrades.length) {
            return;
        }
        ZentiumShopManager.Result result = plugin.getZentiumShopManager()
                .buy(player, upgrades[index]);
        switch (result) {
            case SUCCESS -> {
                player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.7f, 1.4f);
                player.sendMessage("§d§lZENTIUM SHOP §8» §aUpgrade purchased: §f"
                        + upgrades[index].label() + "§a.");
                open(player);
            }
            case MAXED -> ActionBarUtil.sendActionBar(player, "§7This upgrade is already maxed.");
            case NOT_ENOUGH -> ActionBarUtil.sendActionBar(player,
                    "§7You do not have enough Zentium.");
            case UNAVAILABLE -> ActionBarUtil.sendActionBar(player,
                    "§7The Zentium economy is currently unavailable.");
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
