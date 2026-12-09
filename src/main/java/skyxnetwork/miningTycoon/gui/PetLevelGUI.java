package skyxnetwork.miningTycoon.gui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.ItemBuilder;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * Java pet level browser. Bedrock players get the native form version.
 */
public class PetLevelGUI implements Listener {

    private static final String PREFIX = "§8§lPet Levels §7(";
    private static final int PAGE_SIZE = 28;
    private static final int[] SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final MiningTycoon plugin;

    public PetLevelGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, int requestedPage) {
        List<String> petIds = new ArrayList<>(plugin.getItemManager().getAllPetIds());
        int pages = Math.max(1, (int) Math.ceil(petIds.size() / (double) PAGE_SIZE));
        int page = Math.max(0, Math.min(pages - 1, requestedPage));
        Inventory inventory = Bukkit.createInventory(null, 54,
                PREFIX + (page + 1) + "/" + pages + ")");
        fill(inventory);

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        inventory.setItem(4, headerItem(player, data));

        int start = page * PAGE_SIZE;
        int end = Math.min(petIds.size(), start + PAGE_SIZE);
        for (int index = start; index < end; index++) {
            inventory.setItem(SLOTS[index - start], petItem(player, data, petIds.get(index)));
        }

        if (page > 0) {
            inventory.setItem(45, new ItemBuilder(Material.ARROW)
                    .setName("§a« Previous page")
                    .build());
        }
        inventory.setItem(49, new ItemBuilder(Material.BARRIER)
                .setName("§c§lClose")
                .build());
        if (page < pages - 1) {
            inventory.setItem(53, new ItemBuilder(Material.ARROW)
                    .setName("§aNext page »")
                    .build());
        }

        player.openInventory(inventory);
    }

    private ItemStack headerItem(Player player, PlayerData data) {
        String activeId = activePetId(player);
        List<String> lore = new ArrayList<>();
        if (activeId == null) {
            lore.add("§7No pet equipped");
            lore.add("");
            lore.add("§7Equip a pet as your helmet");
            lore.add("§7to start earning pet EXP.");
        } else {
            int level = plugin.getPetLevelManager().getLevel(data, activeId);
            int needed = plugin.getPetLevelManager().getExperienceNeeded(level);
            lore.add("§7Active pet: §d" + plugin.getPetLevelManager().getPetName(activeId));
            lore.add("§7Level: §e" + level + "§7/§e" + plugin.getPetLevelManager().getMaxLevel());
            lore.add("§7Stage: §d" + plugin.getPetLevelManager().getStageName(
                    plugin.getPetLevelManager().getStage(level)));
            lore.add("§7EXP: " + (needed > 0
                    ? "§e" + NumberFormatter.format(
                    plugin.getPetLevelManager().getExperience(data, activeId))
                    + "§7/§e" + NumberFormatter.format(needed)
                    : "§aMAX LEVEL"));
            lore.add("§7EXP bonus: §3+" + NumberFormatter.format(
                    plugin.getPetLevelManager().getExpBonus(data, activeId)) + "✦");
            lore.add("§7Coin bonus: §6+" + NumberFormatter.format(
                    plugin.getPetLevelManager().getMoneyBonus(data, activeId)) + "⛁");
            lore.add("");
            lore.add("§7Mine ore blocks to level up your pet.");
        }
        return new ItemBuilder(Material.BONE)
                .setName("§d§lPet Levels")
                .setLore(lore)
                .build();
    }

    private ItemStack petItem(Player player, PlayerData data, String petId) {
        boolean discovered = data.getDiscoveredPets().contains(petId);
        if (!discovered) {
            ItemStack base = plugin.getItemManager().getPet(petId);
            ItemStack item = base != null ? base : new ItemStack(Material.BONE);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                String name = meta.hasDisplayName()
                        ? ChatColor.stripColor(meta.getDisplayName()) : petId;
                meta.setDisplayName("§8" + name + " §7(Locked)");
                meta.setLore(List.of("§cNot discovered",
                        "§7Find this pet to unlock its progression."));
                item.setItemMeta(meta);
            }
            return item;
        }

        ItemStack item = plugin.getPetLevelManager().buildPetItem(player, petId);
        if (petId.equals(activePetId(player))) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
                lore.add("");
                lore.add("§a✓ Equipped");
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
        }
        return item;
    }

    private String activePetId(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        return helmet == null ? null : plugin.getItemManager().getPetId(helmet);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        String title = event.getView().getTitle();
        if (!title.startsWith("§8§lPet Levels")) {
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
        ItemStack glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE)
                .setName("§7")
                .build();
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, glass);
        }
    }
}
