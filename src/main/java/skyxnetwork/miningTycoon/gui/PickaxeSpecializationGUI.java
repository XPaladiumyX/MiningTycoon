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
import org.bukkit.inventory.meta.ItemMeta;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.managers.PickaxeSpecializationManager;
import skyxnetwork.miningTycoon.utils.ItemBuilder;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * Java pickaxe specialization browser. Bedrock players get the native form.
 */
public class PickaxeSpecializationGUI implements Listener {

    private static final String TITLE = "§8§lPickaxe Specialization";
    private static final int FORTUNE_SLOT = 20;
    private static final int VELOCITY_SLOT = 24;
    private static final int INFO_SLOT = 40;
    private static final int CLOSE_SLOT = 49;

    private final MiningTycoon plugin;

    public PickaxeSpecializationGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (plugin.getItemManager().getPickaxeId(tool) == null) {
            player.sendMessage("§cHold a MiningTycoon pickaxe in your main hand.");
            return;
        }

        PickaxeSpecializationManager manager = plugin.getPickaxeSpecializationManager();
        PickaxeSpecializationManager.Type current = manager.getType(tool);
        Inventory inventory = Bukkit.createInventory(null, 54, TITLE);
        fill(inventory);

        ItemStack header = tool.clone();
        manager.applyLore(header);
        ItemMeta headerMeta = header.getItemMeta();
        if (headerMeta != null) {
            List<String> lore = headerMeta.hasLore()
                    ? new ArrayList<>(headerMeta.getLore()) : new ArrayList<>();
            lore.add("");
            lore.add("§7Current: " + (current == PickaxeSpecializationManager.Type.NONE
                    ? "§8None" : "§d" + current.label()));
            headerMeta.setLore(lore);
            header.setItemMeta(headerMeta);
        }
        inventory.setItem(4, header);

        inventory.setItem(FORTUNE_SLOT, option(
                PickaxeSpecializationManager.Type.FORTUNE,
                "§7Focus: rewards and lucky drops",
                "§7EXP: §a+" + NumberFormatter.format(manager.getFortuneExpPercent()) + "%",
                "§7Coins: §6+" + NumberFormatter.format(manager.getFortuneCoinPercent()) + "%",
                "§7Lucky Drop: §e+" + NumberFormatter.format(manager.getFortuneLuckyChance()) + "% chance",
                current == PickaxeSpecializationManager.Type.FORTUNE));

        inventory.setItem(VELOCITY_SLOT, option(
                PickaxeSpecializationManager.Type.VELOCITY,
                "§7Focus: speed and area mining",
                "§7Haste " + manager.getVelocityHasteName() + " while held",
                "§7VeinMiner: §b+" + NumberFormatter.format(manager.getVelocityVeinChance()) + "% chance",
                "§7Great for fast mining and area clears",
                current == PickaxeSpecializationManager.Type.VELOCITY));

        inventory.setItem(INFO_SLOT, new ItemBuilder(Material.BOOK)
                .setName("§e§lHow it works")
                .setLore("§7Specialization is stored on the pickaxe.",
                        "§7Trades and auction storage keep it.",
                        "§7You can switch at any time.")
                .build());
        inventory.setItem(CLOSE_SLOT, new ItemBuilder(Material.BARRIER)
                .setName("§c§lClose")
                .build());

        player.openInventory(inventory);
    }

    private ItemStack option(PickaxeSpecializationManager.Type type, String focus,
                             String lineOne, String lineTwo, String lineThree, boolean active) {
        List<String> lore = new ArrayList<>();
        lore.add(focus);
        lore.add("");
        lore.add(lineOne);
        lore.add(lineTwo);
        lore.add(lineThree);
        lore.add("");
        lore.add(active ? "§a✓ Active" : "§eClick to apply");
        return new ItemBuilder(type.icon())
                .setName((active ? "§a§l" : type == PickaxeSpecializationManager.Type.FORTUNE
                        ? "§6§l" : "§b§l") + type.label())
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
        if (event.getSlot() != FORTUNE_SLOT && event.getSlot() != VELOCITY_SLOT) {
            return;
        }

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (plugin.getItemManager().getPickaxeId(tool) == null) {
            player.sendMessage("§cHold a MiningTycoon pickaxe in your main hand.");
            player.closeInventory();
            return;
        }
        PickaxeSpecializationManager.Type type = event.getSlot() == FORTUNE_SLOT
                ? PickaxeSpecializationManager.Type.FORTUNE
                : PickaxeSpecializationManager.Type.VELOCITY;
        plugin.getPickaxeSpecializationManager().setType(tool, type);
        player.getInventory().setItemInMainHand(tool);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.7f, 1.3f);
        player.sendMessage("§d§lSPECIALIZATION §8» §fYour pickaxe is now §d" + type.label() + "§f.");
        open(player);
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
