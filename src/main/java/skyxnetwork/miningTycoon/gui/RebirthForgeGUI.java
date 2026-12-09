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
import skyxnetwork.miningTycoon.managers.RebirthForgeManager;
import skyxnetwork.miningTycoon.utils.ActionBarUtil;
import skyxnetwork.miningTycoon.utils.ItemBuilder;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * Java Rebirth Forge. Consumes rebirth fragments and the current endgame gear
 * to craft the Ascendant Pickaxe or permanent Rebirth Cores.
 */
public class RebirthForgeGUI implements Listener {

    private static final String TITLE = "§4Rebirth Forge";
    private static final int PICKAXE_SLOT = 20;
    private static final int CORE_SLOT = 24;
    private static final int INFO_SLOT = 40;
    private static final int CLOSE_SLOT = 49;

    private final MiningTycoon plugin;

    public RebirthForgeGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        RebirthForgeManager manager = plugin.getRebirthForgeManager();
        Inventory inventory = Bukkit.createInventory(null, 54, TITLE);
        fill(inventory);

        int cores = manager.getCores(data);
        String activeBonus = cores > 0
                ? "§aActive bonus: §e+" + NumberFormatter.format(
                        cores * RebirthForgeManager.CORE_BONUS * 100)
                        + "% EXP §7and §6+" + NumberFormatter.format(
                        cores * RebirthForgeManager.CORE_BONUS * 100) + "% coins"
                : "§7No active Rebirth Core bonus yet.";
        inventory.setItem(4, new ItemBuilder(Material.ECHO_SHARD)
                .setName("§4Rebirth Forge")
                .setLore("§7Fragments: §5" + manager.countFragments(player),
                        "§7Rebirth Cores: §5" + cores
                                + "§7/§5" + RebirthForgeManager.MAX_CORES,
                        activeBonus,
                        "§7Balance: §6" + NumberFormatter.format(
                                plugin.getEconomyManager().getBalance(player)),
                        "",
                        "§7Craft endgame gear from rebirth fragments.")
                .build());

        inventory.setItem(PICKAXE_SLOT, pickaxeRecipe(manager, player));
        inventory.setItem(CORE_SLOT, coreRecipe(manager, data, player));

        inventory.setItem(INFO_SLOT, new ItemBuilder(Material.BOOK)
                .setName("§e§lHow it works")
                .setLore("§7Rebirth portals now give §5Rebirth Fragments§7.",
                        "§7Veterans receive fragments for completed rebirths.",
                        "§7Cores give permanent EXP and coin bonuses.",
                        "§7Open §d/mystats §7to see all your active bonuses.",
                        "",
                        "§7Fragments are stored as items and can be traded.")
                .build());
        inventory.setItem(CLOSE_SLOT, new ItemBuilder(Material.BARRIER)
                .setName("§c§lClose")
                .build());

        player.openInventory(inventory);
    }

    private ItemStack pickaxeRecipe(RebirthForgeManager manager, Player player) {
        RebirthForgeManager.Result status = manager.canCraftPickaxe(player);
        List<String> lore = new ArrayList<>();
        lore.add("§7Craft the endgame pickaxe.");
        lore.add("");
        lore.add("§7Requires:");
        lore.add("§8• §f1x Omniscient Pickaxe");
        lore.add("§8• §5" + RebirthForgeManager.PICKAXE_FRAGMENTS
                + "x Rebirth Fragments");
        lore.add("§8• §6" + manager.formatCoins(RebirthForgeManager.PICKAXE_COINS)
                + " coins");
        lore.add("");
        lore.add(statusLine(status));
        ItemStack icon = plugin.getItemManager().getPickaxe("ascendant_pickaxe");
        if (icon == null) {
            icon = new ItemStack(Material.NETHERITE_PICKAXE);
        }
        return new ItemBuilder(icon.getType())
                .setName("§d§lAscendant Pickaxe")
                .setLore(lore)
                .build();
    }

    private ItemStack coreRecipe(RebirthForgeManager manager, PlayerData data, Player player) {
        RebirthForgeManager.Result status = manager.canCraftCore(player);
        int cores = manager.getCores(data);
        List<String> lore = new ArrayList<>();
        lore.add("§7Permanent account upgrade.");
        lore.add("§7Bonus: §e+2% EXP §7and §6+2% coins §7per core.");
        lore.add("");
        lore.add("§7Cores: §5" + cores + "§7/§5" + RebirthForgeManager.MAX_CORES);
        if (cores > 0) {
            double active = cores * RebirthForgeManager.CORE_BONUS * 100;
            lore.add("§aActive: §e+" + NumberFormatter.format(active)
                    + "% EXP §7and §6+" + NumberFormatter.format(active) + "% coins");
        }
        lore.add("§7Requires:");
        lore.add("§8• §58 Rebirth Fragments");
        lore.add("§8• §6" + manager.formatCoins(RebirthForgeManager.CORE_COINS)
                + " coins");
        lore.add("");
        lore.add(statusLine(status));
        return new ItemBuilder(Material.NETHER_STAR)
                .setName("§5§lRebirth Core")
                .setLore(lore)
                .build();
    }

    private String statusLine(RebirthForgeManager.Result status) {
        return switch (status) {
            case SUCCESS -> "§aClick to craft";
            case MAXED -> "§aMaxed";
            case NO_FRAGMENTS -> "§cNot enough Rebirth Fragments";
            case NO_PICKAXE -> "§cOmniscient Pickaxe required";
            case NO_COINS -> "§cNot enough coins";
            case UNAVAILABLE -> "§cCrafting is unavailable";
        };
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
        if (event.getSlot() != PICKAXE_SLOT && event.getSlot() != CORE_SLOT) {
            return;
        }
        RebirthForgeManager.Result result = event.getSlot() == PICKAXE_SLOT
                ? plugin.getRebirthForgeManager().craftPickaxe(player)
                : plugin.getRebirthForgeManager().craftCore(player);
        if (result == RebirthForgeManager.Result.SUCCESS) {
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8f, 1.2f);
            if (event.getSlot() == PICKAXE_SLOT) {
                player.sendMessage("§4§lREBIRTH FORGE §8» §aCrafted the §dAscendant Pickaxe§a.");
            } else {
                PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
                int cores = plugin.getRebirthForgeManager().getCores(data);
                double active = cores * RebirthForgeManager.CORE_BONUS * 100;
                player.sendMessage("§4§lREBIRTH FORGE §8» §aCrafted Rebirth Core §e"
                        + cores + "§7/§5" + RebirthForgeManager.MAX_CORES
                        + "§a. Active: §e+" + NumberFormatter.format(active)
                        + "% EXP §7and §6+" + NumberFormatter.format(active) + "% coins§a.");
            }
            open(player);
        } else {
            ActionBarUtil.sendActionBar(player, "§7" + switch (result) {
                case MAXED -> "This upgrade is already maxed.";
                case NO_FRAGMENTS -> "You need more Rebirth Fragments.";
                case NO_PICKAXE -> "You need an Omniscient Pickaxe.";
                case NO_COINS -> "You need more coins.";
                default -> "Crafting is unavailable.";
            });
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
