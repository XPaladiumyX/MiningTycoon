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
import skyxnetwork.miningTycoon.managers.DailyContractManager;
import skyxnetwork.miningTycoon.utils.ActionBarUtil;
import skyxnetwork.miningTycoon.utils.ItemBuilder;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * Java daily-contract browser. Bedrock players get the native form version.
 */
public class DailyContractGUI implements Listener {

    private static final String TITLE = "§8§lDaily Contracts";
    private static final int[] CONTRACT_SLOTS = {20, 22, 24};
    private static final int BONUS_SLOT = 40;
    private static final int CLOSE_SLOT = 49;

    private final MiningTycoon plugin;

    public DailyContractGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        plugin.getDailyContractManager().ensureDaily(player);
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        Inventory inventory = Bukkit.createInventory(null, 54, TITLE);
        fill(inventory);

        int claimed = plugin.getDailyContractManager().claimedCount(data);
        inventory.setItem(4, new ItemBuilder(Material.CLOCK)
                .setName("§6§lDaily Contracts")
                .setLore("§7Date: §e" + data.getContractDate(),
                        "§7Resets in: §e" + formatReset(plugin.getDailyContractManager().secondsUntilReset()),
                        "§7Claimed: §e" + claimed + "§7/§e" + DailyContractManager.CONTRACT_COUNT,
                        "",
                        "§7Mine ore blocks to complete all 3",
                        "§7contracts and unlock the daily bonus.")
                .build());

        List<PlayerData.ContractState> contracts = data.getDailyContracts();
        for (int i = 0; i < contracts.size() && i < CONTRACT_SLOTS.length; i++) {
            inventory.setItem(CONTRACT_SLOTS[i], contractItem(contracts.get(i)));
        }

        inventory.setItem(BONUS_SLOT, bonusItem(data));
        inventory.setItem(CLOSE_SLOT, new ItemBuilder(Material.BARRIER)
                .setName("§c§lClose")
                .build());

        player.openInventory(inventory);
    }

    private ItemStack contractItem(PlayerData.ContractState contract) {
        DailyContractManager.Type type = DailyContractManager.Type.fromKey(contract.getType());
        Material icon = switch (type) {
            case ORE_RUSH -> Material.DIAMOND_PICKAXE;
            case MINE_ZONE -> {
                Material mineIcon = plugin.getCollectionLogManager().getMineIcon(contract.getZone());
                yield mineIcon != null ? mineIcon : Material.IRON_PICKAXE;
            }
            case MINE_TOUR -> Material.COMPASS;
        };

        boolean ready = !contract.isClaimed() && contract.getProgress() >= contract.getTarget();
        List<String> lore = new ArrayList<>();
        lore.add("§7" + plugin.getDailyContractManager().describe(contract));
        lore.add("");
        lore.add("§7Progress: §e" + NumberFormatter.format(contract.getProgress())
                + "§7/§e" + NumberFormatter.format(contract.getTarget()));
        lore.add(bar(contract.getProgress(), contract.getTarget()));
        lore.add("");
        lore.add("§7Reward: §e" + NumberFormatter.format(contract.getRewardExp()) + " EXP");
        lore.add("§7Coins: §6" + NumberFormatter.format(contract.getRewardCoins()));
        lore.add("");
        lore.add(ready ? "§eClick to claim" : contract.isClaimed() ? "§a✓ Claimed" : "§7In progress");

        return new ItemBuilder(icon)
                .setName((ready ? "§e§l" : contract.isClaimed() ? "§a§l" : "§b§l") + type.label())
                .setLore(lore)
                .build();
    }

    private ItemStack bonusItem(PlayerData data) {
        boolean allClaimed = plugin.getDailyContractManager().allClaimed(data);
        boolean claimed = data.isContractBonusClaimed();
        List<String> lore = new ArrayList<>();
        lore.add("§7Complete and claim all 3 contracts");
        lore.add("");
        if (claimed) {
            lore.add("§a✓ Claimed");
        } else if (allClaimed) {
            lore.add("§7Reward: §e" + NumberFormatter.format(plugin.getDailyContractManager().bonusExp(data)) + " EXP");
            lore.add("§7Coins: §6" + NumberFormatter.format(plugin.getDailyContractManager().bonusCoins(data)));
            lore.add("");
            lore.add("§eClick to claim");
        } else {
            lore.add("§7Claimed: §e" + plugin.getDailyContractManager().claimedCount(data)
                    + "§7/§e" + DailyContractManager.CONTRACT_COUNT);
            lore.add("§7Keep mining to unlock the bonus.");
        }
        return new ItemBuilder(Material.NETHER_STAR)
                .setName("§d§lDaily Bonus")
                .setLore(lore)
                .build();
    }

    private String bar(int progress, int target) {
        int filled = target <= 0 ? 0 : (int) Math.round(10.0 * Math.min(progress, target) / target);
        StringBuilder builder = new StringBuilder("§8[");
        for (int i = 0; i < 10; i++) {
            builder.append(i < filled ? "§a▇" : "§7▇");
        }
        return builder.append("§8]").toString();
    }

    private String formatReset(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        return Math.max(1, minutes) + "m";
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

        int slot = event.getSlot();
        if (slot == CLOSE_SLOT) {
            player.closeInventory();
            return;
        }
        if (slot == BONUS_SLOT) {
            if (plugin.getDailyContractManager().claimBonus(player)) {
                open(player);
            } else {
                ActionBarUtil.sendActionBar(player, "§7Claim all 3 contracts first.");
            }
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        for (int index = 0; index < CONTRACT_SLOTS.length; index++) {
            if (slot == CONTRACT_SLOTS[index]) {
                if (index < data.getDailyContracts().size()
                        && data.getDailyContracts().get(index).isClaimed()) {
                    return;
                }
                if (plugin.getDailyContractManager().claim(player, index)) {
                    open(player);
                } else {
                    ActionBarUtil.sendActionBar(player, "§7This contract is not complete yet.");
                }
                return;
            }
        }
    }

    private void fill(Inventory inventory) {
        ItemStack glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setName("§7").build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, glass);
        }
    }
}
