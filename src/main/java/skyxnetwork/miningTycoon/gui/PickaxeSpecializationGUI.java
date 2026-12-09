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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Java pickaxe workshop. If the player is not holding a pickaxe, it opens a
 * selectable list of the pickaxes in their inventory instead.
 */
public class PickaxeSpecializationGUI implements Listener {

    private static final String WORKSHOP_TITLE = "§8§lPickaxe Workshop";
    private static final String SELECTOR_PREFIX = "§8§lSelect Pickaxe §7(";
    private static final int PAGE_SIZE = 28;
    private static final int[] SELECTOR_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };
    private static final int FORTUNE_SLOT = 20;
    private static final int VELOCITY_SLOT = 24;
    private static final int INFO_SLOT = 40;
    private static final int CHANGE_SLOT = 45;
    private static final int CLOSE_SLOT = 49;
    private static final int PREVIOUS_SLOT = 45;
    private static final int NEXT_SLOT = 53;

    private final MiningTycoon plugin;
    private final Map<UUID, Integer> targets = new HashMap<>();

    public PickaxeSpecializationGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    /**
     * Entry point used by /specialize and the menu button.
     */
    public void open(Player player) {
        int heldSlot = plugin.getPickaxeSpecializationManager().getHeldPickaxeSlot(player);
        if (heldSlot >= 0) {
            openWorkshop(player, heldSlot);
            return;
        }
        List<Integer> slots = plugin.getPickaxeSpecializationManager().getPickaxeSlots(player);
        if (slots.isEmpty()) {
            player.sendMessage("§cYou have no MiningTycoon pickaxe in your inventory.");
            return;
        }
        if (slots.size() == 1) {
            openWorkshop(player, slots.get(0));
            return;
        }
        openSelector(player, 0);
    }

    private void openSelector(Player player, int requestedPage) {
        PickaxeSpecializationManager manager = plugin.getPickaxeSpecializationManager();
        List<Integer> slots = manager.getPickaxeSlots(player);
        if (slots.isEmpty()) {
            targets.remove(player.getUniqueId());
            player.sendMessage("§cYou have no MiningTycoon pickaxe in your inventory.");
            return;
        }
        targets.remove(player.getUniqueId());
        int pages = Math.max(1, (int) Math.ceil(slots.size() / (double) PAGE_SIZE));
        int page = Math.max(0, Math.min(pages - 1, requestedPage));
        Inventory inventory = Bukkit.createInventory(null, 54,
                SELECTOR_PREFIX + (page + 1) + "/" + pages + ")");
        fill(inventory);

        inventory.setItem(4, new ItemBuilder(Material.DIAMOND_PICKAXE)
                .setName("§d§lSelect a Pickaxe")
                .setLore("§7Choose the pickaxe you want to customize.",
                        "§7Only pickaxes in your inventory are listed.")
                .build());

        int start = page * PAGE_SIZE;
        int end = Math.min(slots.size(), start + PAGE_SIZE);
        for (int index = start; index < end; index++) {
            int slot = slots.get(index);
            ItemStack item = manager.getPickaxeAt(player, slot);
            if (item == null) {
                continue;
            }
            ItemStack display = item.clone();
            manager.applyLore(display);
            ItemMeta meta = display.getItemMeta();
            if (meta != null) {
                List<String> lore = meta.hasLore()
                        ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
                lore.add("");
                lore.add("§eClick to select");
                meta.setLore(lore);
                display.setItemMeta(meta);
            }
            inventory.setItem(SELECTOR_SLOTS[index - start], display);
        }

        if (page > 0) {
            inventory.setItem(PREVIOUS_SLOT, new ItemBuilder(Material.ARROW)
                    .setName("§a« Previous page")
                    .build());
        }
        inventory.setItem(CLOSE_SLOT, new ItemBuilder(Material.BARRIER)
                .setName("§c§lClose")
                .build());
        if (page < pages - 1) {
            inventory.setItem(NEXT_SLOT, new ItemBuilder(Material.ARROW)
                    .setName("§aNext page »")
                    .build());
        }
        player.openInventory(inventory);
    }

    private void openWorkshop(Player player, int slot) {
        PickaxeSpecializationManager manager = plugin.getPickaxeSpecializationManager();
        ItemStack tool = manager.getPickaxeAt(player, slot);
        if (tool == null) {
            open(player);
            return;
        }
        targets.put(player.getUniqueId(), slot);
        String pickaxeId = plugin.getItemManager().getPickaxeId(tool);
        PickaxeSpecializationManager.Type current = manager.getType(tool);
        Inventory inventory = Bukkit.createInventory(null, 54, WORKSHOP_TITLE);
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
        if (manager.getPickaxeSlots(player).size() > 1) {
            inventory.setItem(CHANGE_SLOT, new ItemBuilder(Material.CHEST)
                    .setName("§eChange pickaxe")
                    .setLore("§7Select another pickaxe from your inventory.")
                    .build());
        }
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
        String title = event.getView().getTitle();
        if (title.startsWith(SELECTOR_PREFIX)) {
            event.setCancelled(true);
            handleSelectorClick(player, title, event.getSlot());
            return;
        }
        if (!title.equals(WORKSHOP_TITLE)) {
            return;
        }
        event.setCancelled(true);
        if (event.getSlot() == CLOSE_SLOT) {
            player.closeInventory();
            return;
        }
        if (event.getSlot() == CHANGE_SLOT) {
            openSelector(player, 0);
            return;
        }
        if (event.getSlot() != FORTUNE_SLOT && event.getSlot() != VELOCITY_SLOT) {
            return;
        }

        Integer slot = targets.get(player.getUniqueId());
        if (slot == null) {
            open(player);
            return;
        }
        PickaxeSpecializationManager manager = plugin.getPickaxeSpecializationManager();
        ItemStack tool = manager.getPickaxeAt(player, slot);
        if (tool == null) {
            player.sendMessage("§cThat pickaxe is no longer in your inventory.");
            open(player);
            return;
        }
        PickaxeSpecializationManager.Type type = event.getSlot() == FORTUNE_SLOT
                ? PickaxeSpecializationManager.Type.FORTUNE
                : PickaxeSpecializationManager.Type.VELOCITY;
        manager.setType(tool, type);
        player.getInventory().setItem(slot, tool);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.7f, 1.3f);
        player.sendMessage("§d§lPICKAXE WORKSHOP §8» §fYour pickaxe is now §d"
                + type.label() + "§f.");
        openWorkshop(player, slot);
    }

    private void handleSelectorClick(Player player, String title, int clickedSlot) {
        if (clickedSlot == CLOSE_SLOT) {
            player.closeInventory();
            return;
        }
        int position = -1;
        for (int i = 0; i < SELECTOR_SLOTS.length; i++) {
            if (SELECTOR_SLOTS[i] == clickedSlot) {
                position = i;
                break;
            }
        }
        if (position < 0) {
            if (clickedSlot == PREVIOUS_SLOT) {
                openSelector(player, parsePage(title) - 1);
            } else if (clickedSlot == NEXT_SLOT) {
                openSelector(player, parsePage(title) + 1);
            }
            return;
        }
        List<Integer> slots = plugin.getPickaxeSpecializationManager().getPickaxeSlots(player);
        int index = parsePage(title) * PAGE_SIZE + position;
        if (index < 0 || index >= slots.size()) {
            openSelector(player, 0);
            return;
        }
        openWorkshop(player, slots.get(index));
    }

    private int parsePage(String title) {
        try {
            // Titles use zero-based requested pages internally.
            String part = title.substring(title.lastIndexOf('(') + 1, title.lastIndexOf('/'));
            return Math.max(0, Integer.parseInt(part.trim()) - 1);
        } catch (Exception ignored) {
            return 0;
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
