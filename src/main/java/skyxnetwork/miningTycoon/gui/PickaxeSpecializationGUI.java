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
 * Java pickaxe workshop. Shows the held pickaxe's current enchants, the two
 * specialization paths and how each path adds to those enchants.
 */
public class PickaxeSpecializationGUI implements Listener {

    private static final String TITLE = "§8§lPickaxe Workshop";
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
        String pickaxeId = plugin.getItemManager().getPickaxeId(tool);
        if (pickaxeId == null) {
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
            lore.add("§8Current enchants");
            addEnchantLore(lore, tool, pickaxeId);
            lore.add("");
            lore.add("§7Current path: " + (current == PickaxeSpecializationManager.Type.NONE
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
                "§7Lucky Miner: §e+" + manager.getFortuneLuckyTierBonus() + " tier"
                        + (manager.getFortuneLuckyTierBonus() == 1 ? "" : "s"),
                current == PickaxeSpecializationManager.Type.FORTUNE));

        boolean hasHaste = manager.hasHasteEnchant(tool);
        inventory.setItem(VELOCITY_SLOT, option(
                PickaxeSpecializationManager.Type.VELOCITY,
                "§7Focus: speed and area mining",
                hasHaste
                        ? "§7Haste procs: §b+" + manager.getVelocityHasteProcBonus() + " level"
                        + ", +" + NumberFormatter.format(
                        (manager.getVelocityHasteDurationMultiplier() - 1.0) * 100.0) + "% duration"
                        : "§7Haste " + manager.getVelocityHasteName() + " while held",
                "§7VeinMiner: §b+" + NumberFormatter.format(manager.getVelocityVeinChance())
                        + "% if enchanted",
                "§7Base VeinMiner: §b+" + NumberFormatter.format(
                        manager.getVelocityBaseVeinChance()) + "% if not",
                current == PickaxeSpecializationManager.Type.VELOCITY));

        inventory.setItem(INFO_SLOT, new ItemBuilder(Material.BOOK)
                .setName("§e§lHow it works")
                .setLore("§7Path bonuses add to your current enchants.",
                        "§7The path is stored on the pickaxe.",
                        "§7Trades and auction storage keep it.",
                        "§7You can switch at any time.")
                .build());
        inventory.setItem(CLOSE_SLOT, new ItemBuilder(Material.BARRIER)
                .setName("§c§lClose")
                .build());

        player.openInventory(inventory);
    }

    private void addEnchantLore(List<String> lore, ItemStack tool, String pickaxeId) {
        int hasteLevel = plugin.getItemManager().getPickaxeHasteLevel(pickaxeId);
        int hasteDuration = plugin.getItemManager().getPickaxeHasteDuration(pickaxeId);
        int lucky = plugin.getItemManager().getPickaxeLuckyMinerLevel(pickaxeId);
        int efficiency = plugin.getItemManager().getPickaxesConfig()
                .getInt(pickaxeId + ".efficiency", 0);
        int tempo = plugin.getItemManager().getPickaxeTempoLevel(pickaxeId);
        int vein = plugin.getItemManager().getPickaxeVeinMinerLevel(pickaxeId);
        if (vein <= 0) {
            vein = plugin.getItemManager().getPickaxeVeinMinerLevelFromItem(tool);
        }
        boolean godPick = plugin.getItemManager().getPickaxeGodPickLevel(pickaxeId) > 0
                || plugin.getItemManager().hasGodPickEnchant(tool);

        lore.add(hasteLevel > 0
                ? "§7Haste: §eLevel " + hasteLevel
                + (hasteDuration > 0 ? ", " + hasteDuration + "s" : "")
                : "§7Haste: §8None");
        lore.add("§7Lucky Miner: §e" + lucky);
        lore.add("§7Efficiency: §e" + efficiency);
        lore.add("§7Tempo: §e" + tempo);
        lore.add(vein > 0 ? "§7VeinMiner: §e" + vein : "§7VeinMiner: §8None");
        lore.add(godPick ? "§7GodPick: §aYes" : "§7GodPick: §8No");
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
        player.sendMessage("§d§lPICKAXE WORKSHOP §8» §fYour pickaxe is now §d"
                + type.label() + "§f.");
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
