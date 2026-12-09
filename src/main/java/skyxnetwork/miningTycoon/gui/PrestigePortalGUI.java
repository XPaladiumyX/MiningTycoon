package skyxnetwork.miningTycoon.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.managers.PrestigePortalManager;
import skyxnetwork.miningTycoon.utils.ItemBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PrestigePortalGUI implements Listener {

    private final MiningTycoon plugin;
    private final Map<UUID, String> pendingPrestige = new HashMap<>();

    private static final int GUI_SIZE = 36;

    public PrestigePortalGUI(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    public void openPrestigeGUI(Player player, PrestigePortalManager.PrestigePortal portal) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        Inventory inv = Bukkit.createInventory(null, GUI_SIZE, "§d§l⚡ Prestige Portal ⚡");

        // Glass filler
        fillBorder(inv);

        // Portal info — centre haut
        inv.setItem(4, new ItemBuilder(Material.NETHER_STAR)
                .setName("§d§lPrestige Portal")
                .setLore(
                        "§7Type: §e" + portal.getType().toUpperCase(),
                        "§7Required Level: §6" + portal.getLevelRequirement(),
                        "",
                        "§7Your Level: §6" + data.getLevel(),
                        "§7Your Prestige: §d" + data.getPrestige()
                )
                .build());

        ConfigurationSection rewards = plugin.getConfig()
                .getConfigurationSection("prestige." + portal.getType() + ".rewards");

        List<ItemStack> rewardItems = new ArrayList<>();

        if (rewards != null) {
            if (rewards.contains("fragments") || rewards.contains("diamonds")) {
                int fragments = rewards.getInt("fragments", rewards.getInt("diamonds", 0));
                rewardItems.add(new ItemBuilder(Material.ECHO_SHARD)
                        .setName("§5§lRebirth Fragments")
                        .setLore("§7You will receive:", "§f  " + fragments + " fragment(s)")
                        .build());
            }
            if (rewards.contains("zentium")) {
                rewardItems.add(new ItemBuilder(Material.AMETHYST_SHARD)
                        .setName("§d§l✦ Zentium Reward")
                        .setLore("§7You will receive:", "§f  " + rewards.getInt("zentium") + " Zentium")
                        .build());
            }
            if (rewards.contains("rebirth-points")) {
                int points = rewards.getInt("rebirth-points");
                rewardItems.add(new ItemBuilder(Material.ECHO_SHARD)
                        .setName("§5§l✪ Prestige Points")
                        .setLore("§7You will receive:", "§f  " + points + " Prestige Point(s)")
                        .build());
            }
        }

        // Centrer les rewards sur la ligne 2 (slots 9-17)
        int[] rewardSlots = centerSlots(rewardItems.size(), 10, 16);
        for (int i = 0; i < rewardItems.size(); i++) {
            inv.setItem(rewardSlots[i], rewardItems.get(i));
        }

        // Warning — centre ligne 3
        inv.setItem(22, new ItemBuilder(Material.BARRIER)
                .setName("§c§l⚠ WARNING")
                .setLore(
                        "§7You will be reset to:",
                        "§f  • §6Level 1",
                        "§f  • §30 EXP",
                        "§f  • §6All Coins",
                        "",
                        "§7You will keep:",
                        "§f  • §dAll your items",
                        "§f  • §dAll your stats"
                )
                .build());

        // Buttons — centre ligne 4
        inv.setItem(29, new ItemBuilder(Material.LIME_TERRACOTTA)
                .setName("§a§l✔ YES, I WANT TO PRESTIGE")
                .setLore("§7Click to continue", "§7to final confirmation")
                .build());

        inv.setItem(33, new ItemBuilder(Material.RED_TERRACOTTA)
                .setName("§c§l✖ NO, CANCEL")
                .setLore("§7Click to cancel", "§7and exit the portal")
                .build());

        pendingPrestige.put(player.getUniqueId(), portal.getType());
        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
    }

    private void openFinalConfirmation(Player player, String portalType) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int rebirthPoints = plugin.getConfig().getInt("prestige." + portalType + ".rewards.rebirth-points", 1);

        Inventory inv = Bukkit.createInventory(null, GUI_SIZE, "§c§l⚠ FINAL CONFIRMATION ⚠");

        fillBorder(inv);

        inv.setItem(4, new ItemBuilder(Material.TNT)
                .setName("§c§l⚠ FINAL WARNING ⚠")
                .setLore(
                        "§7This action is §c§lIRREVERSIBLE§7!",
                        "",
                        "§7You are about to:",
                        "§f  • §6Reset to Level 1",
                        "§f  • §3Lose all your EXP",
                        "§f  • §6Lose all your Coins",
                        "§f  • §dGain +" + rebirthPoints + " Prestige",
                        "",
                        "§7Current Stats:",
                        "§f  Level: §6" + data.getLevel(),
                        "§f  Prestige: §d" + data.getPrestige(),
                        "",
                        "§7After Prestige:",
                        "§f  Level: §61",
                        "§f  Prestige: §d" + (data.getPrestige() + rebirthPoints)
                )
                .build());

        inv.setItem(29, new ItemBuilder(Material.LIME_WOOL)
                .setName("§a§l✔ CONFIRM PRESTIGE")
                .setLore("§7Click to §a§lCONFIRM", "§7and execute prestige")
                .build());

        inv.setItem(33, new ItemBuilder(Material.RED_WOOL)
                .setName("§c§l✖ CANCEL")
                .setLore("§7Click to §c§lCANCEL", "§7and keep your progress")
                .build());

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.5f, 1.0f);
    }

    private void fillBorder(Inventory inv) {
        ItemStack glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setName("§7").build();
        for (int i = 0; i < GUI_SIZE; i++) {
            if (inv.getItem(i) == null || inv.getItem(i).getType() == Material.AIR) {
                inv.setItem(i, glass);
            }
        }
    }

    private int[] centerSlots(int count, int rangeStartInclusive, int rangeEndInclusive) {
        int range = rangeEndInclusive - rangeStartInclusive + 1;
        int start = rangeStartInclusive + (range - count) / 2;
        int[] slots = new int[count];
        for (int i = 0; i < count; i++) {
            slots[i] = start + i;
        }
        return slots;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();

        if (title.equals("§d§l⚡ Prestige Portal ⚡")) {
            event.setCancelled(true);
            if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.GRAY_STAINED_GLASS_PANE) return;

            switch (event.getSlot()) {
                case 29:
                    String portalType = pendingPrestige.get(player.getUniqueId());
                    if (portalType != null) { player.closeInventory(); openFinalConfirmation(player, portalType); }
                    break;
                case 33:
                    player.closeInventory();
                    pendingPrestige.remove(player.getUniqueId());
                    player.sendMessage("§7Prestige cancelled.");
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
                    break;
            }
        } else if (title.equals("§c§l⚠ FINAL CONFIRMATION ⚠")) {
            event.setCancelled(true);
            if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.GRAY_STAINED_GLASS_PANE) return;

            String portalType = pendingPrestige.get(player.getUniqueId());
            if (portalType == null) { player.closeInventory(); return; }

            switch (event.getSlot()) {
                case 29:
                    player.closeInventory();
                    pendingPrestige.remove(player.getUniqueId());
                    plugin.getPrestigePortalManager().executePrestige(player, portalType);
                    break;
                case 33:
                    player.closeInventory();
                    pendingPrestige.remove(player.getUniqueId());
                    player.sendMessage("§7Prestige cancelled.");
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
                    break;
            }
        }
    }

    public void clearPending(UUID uuid) { pendingPrestige.remove(uuid); }
    public boolean hasPending(UUID uuid) { return pendingPrestige.containsKey(uuid); }
}
