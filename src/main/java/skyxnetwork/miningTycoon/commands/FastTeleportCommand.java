package skyxnetwork.miningTycoon.commands;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.managers.FastTPManager;
import skyxnetwork.miningTycoon.utils.ColorUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FastTeleportCommand implements CommandExecutor {

    private final MiningTycoon plugin;
    private static final int GUI_SIZE = 54;
    private static final int ZONES_PER_PAGE = 28;
    private static final int MAX_ZONES = 40;

    public FastTeleportCommand(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cOnly players can use this command!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            if (plugin.getBedrockSupport() != null
                    && plugin.getBedrockSupport().isBedrock(player)
                    && plugin.getBedrockSupport().openFastTravel(player, 0)) {
                return true;
            }
            openFastTPGUI(player, 0);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "zone":
                if (args.length < 2) { player.sendMessage("§cUsage: /fasttp zone <number>"); return true; }
                return handleZoneTeleport(player, args[1]);

            case "set":
                if (!player.hasPermission("miningtycoon.admin")) { player.sendMessage("§cNo permission!"); return true; }
                if (args.length < 2) { player.sendMessage("§cUsage: /fasttp set <zone>"); return true; }
                return handleSetLocation(player, args[1]);

            case "config":
                if (!player.hasPermission("miningtycoon.admin")) { player.sendMessage("§cNo permission!"); return true; }
                if (args.length < 5) {
                    player.sendMessage("§cUsage: /fasttp config <zone> <material> <money> <exp>");
                    player.sendMessage("§7Example: /fasttp config 2 IRON_ORE 10 15");
                    return true;
                }
                return handleConfig(player, args[1], args[2], args[3], args[4]);

            case "reload":
                if (!player.hasPermission("miningtycoon.admin")) { player.sendMessage("§cNo permission!"); return true; }
                plugin.getFastTPManager().reload();
                player.sendMessage("§7[§6MiningTycoon§7] §aFastTP locations reloaded!");
                return true;

            default:
                return handleZoneTeleport(player, args[0]);
        }
    }

    private boolean handleZoneTeleport(Player player, String zoneArg) {
        int zone;
        try { zone = Integer.parseInt(zoneArg); }
        catch (NumberFormatException e) { player.sendMessage("§cInvalid zone number!"); return true; }

        if (zone < 1 || zone > MAX_ZONES) { player.sendMessage("§cZone must be between 1 and " + MAX_ZONES + "!"); return true; }
        if (!plugin.getFastTPManager().hasLocation(zone)) { player.sendMessage("§cNo teleport location set for zone " + zone + "!"); return true; }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int required = plugin.getZoneManager().getZoneRequirement(zone);
        if (data.getLevel() < required) {
            player.sendMessage("§7[§e!§7] §cYou need to be level §6" + required + " §cto teleport to zone " + zone + "!");
            return true;
        }

        player.teleport(plugin.getFastTPManager().getLocation(zone));
        plugin.getCollectionLogManager().discoverMine(player, zone);
        player.sendMessage("§7[§e!§7] §aTeleported to zone " + zone + "!");
        return true;
    }

    private boolean handleSetLocation(Player player, String zoneArg) {
        int zone;
        try { zone = Integer.parseInt(zoneArg); }
        catch (NumberFormatException e) { player.sendMessage("§cInvalid zone number!"); return true; }

        if (zone < 1 || zone > MAX_ZONES) { player.sendMessage("§cZone must be between 1 and " + MAX_ZONES + "!"); return true; }

        Location loc = player.getLocation();
        plugin.getFastTPManager().setLocation(zone, loc);
        player.sendMessage("§7[§6MiningTycoon§7] §aFastTP location for zone " + zone + " set!");
        player.sendMessage("§7  X:" + String.format("%.1f", loc.getX()) + " Y:" + String.format("%.1f", loc.getY()) + " Z:" + String.format("%.1f", loc.getZ()));
        return true;
    }

    private boolean handleConfig(Player player, String zoneArg, String materialArg, String moneyArg, String expArg) {
        int zone;
        try { zone = Integer.parseInt(zoneArg); }
        catch (NumberFormatException e) { player.sendMessage("§cInvalid zone number!"); return true; }

        if (zone < 1 || zone > MAX_ZONES) { player.sendMessage("§cZone must be between 1 and " + MAX_ZONES + "!"); return true; }

        Material block = Material.getMaterial(materialArg.toUpperCase());
        if (block == null || !block.isItem()) {
            player.sendMessage("§cInvalid material: " + materialArg + " (must be an item)");
            player.sendMessage("§7Use Bukkit material names like: IRON_ORE, COAL_ORE, DIAMOND_ORE...");
            return true;
        }

        int money, exp;
        try {
            money = Integer.parseInt(moneyArg);
            exp = Integer.parseInt(expArg);
        } catch (NumberFormatException e) {
            player.sendMessage("§cMoney and exp must be numbers!");
            return true;
        }

        plugin.getFastTPManager().setConfig(zone, block, money, exp);
        player.sendMessage("§7[§6MiningTycoon§7] §aZone " + zone + " configured: §f" + block.name() + " §6+" + money + "⛁ §3+" + exp + "✦");
        return true;
    }

    public void openFastTPGUI(Player player, int page) {
        Map<Integer, FastTPManager.ZoneEntry> allZones = plugin.getFastTPManager().getAllZones();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        int totalPages = (int) Math.ceil((double) MAX_ZONES / ZONES_PER_PAGE);
        if (page < 0) page = 0;
        if (page >= totalPages) page = totalPages - 1;

        Inventory inv = Bukkit.createInventory(null, GUI_SIZE, "§8Fast Teleport §7(Page " + (page + 1) + "/" + totalPages + ")");

        int startZone = page * ZONES_PER_PAGE + 1;
        int endZone = Math.min(startZone + ZONES_PER_PAGE - 1, MAX_ZONES);

        // Layout: use slots 10-16, 19-25, 28-34, 37-43 (28 slots per page)
        int[] layoutSlots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};

        for (int zone = startZone; zone <= endZone; zone++) {
            int slotIndex = zone - startZone;
            if (slotIndex >= layoutSlots.length) break;
            int slot = layoutSlots[slotIndex];

            FastTPManager.ZoneEntry entry = allZones.get(zone);
            int required = plugin.getZoneManager().getZoneRequirement(zone);
            boolean hasAccess = required == 0 || data.getLevel() >= required;

            Material blockMaterial = entry != null ? entry.block : Material.BARRIER;
            if (entry != null && blockMaterial != null && blockMaterial.isItem()) {
                // Use configured block
            } else {
                blockMaterial = Material.BARRIER;
            }

            int money = entry != null ? entry.money : 0;
            int exp = entry != null ? entry.exp : 0;
            String zoneName = formatZoneName(zone, entry);

            ItemStack item = new ItemStack(blockMaterial != null ? blockMaterial : Material.BARRIER);
            ItemMeta meta = item.getItemMeta();

            if (hasAccess) {
                meta.setDisplayName("§f§l" + zoneName);
            } else {
                meta.setDisplayName("§7§l" + zoneName + " §c§lLOCKED");
            }

            List<String> lore = new ArrayList<>();
            if (money > 0 || exp > 0) {
                lore.add("§6+" + formatNumber(money) + "⛁ §8| §3+" + formatNumber(exp) + "✦");
            }
            lore.add("");

            if (hasAccess) {
                lore.add("§a✔ §7Unlocked");
            } else {
                lore.add("§c✖ §7Required §bLevel " + required + "+");
            }

            lore.add("");
            if (hasAccess) {
                lore.add("§eClick to teleport!");
            }

            meta.setLore(ColorUtil.translate(lore));
            item.setItemMeta(meta);
            inv.setItem(slot, item);
        }

        // Navigation arrows
        if (page > 0) {
            inv.setItem(45, createNavItem(Material.ARROW, "§a← Previous Page"));
        }
        inv.setItem(49, createNavItem(Material.BARRIER, "§cClose"));
        if (page < totalPages - 1) {
            inv.setItem(53, createNavItem(Material.ARROW, "§aNext Page →"));
        }

        player.openInventory(inv);
    }

    private ItemStack createNavItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private String formatZoneName(int zone, FastTPManager.ZoneEntry entry) {
        if (entry != null && entry.block != null) {
            return formatBlockName(entry.block.name());
        }
        return "Zone " + zone;
    }

    private String formatBlockName(String materialName) {
        String[] parts = materialName.toLowerCase().replace("_", " ").split(" ");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(part.substring(0, 1).toUpperCase() + part.substring(1));
        }
        return sb.toString();
    }

    private String formatNumber(int num) {
        if (num >= 1000000) return String.format("%.1fM", num / 1000000.0);
        if (num >= 1000) return String.format("%.1fK", num / 1000.0);
        return String.valueOf(num);
    }

    public void handleFastTPClick(Player player, int slot) {
        String title = player.getOpenInventory().getTitle();

        // Parse page from title
        int page = 0;
        try {
            String pagePart = title.split("Page ")[1].split("/")[0].trim();
            page = Integer.parseInt(pagePart) - 1;
        } catch (Exception ignored) {}

        int startZone = page * ZONES_PER_PAGE + 1;

        int[] layoutSlots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};

        // Check navigation
        if (slot == 45) { player.closeInventory(); openFastTPGUI(player, page - 1); return; }
        if (slot == 49) { player.closeInventory(); return; }
        if (slot == 53) { player.closeInventory(); openFastTPGUI(player, page + 1); return; }

        // Find which zone slot was clicked
        for (int i = 0; i < layoutSlots.length; i++) {
            if (layoutSlots[i] == slot) {
                int zone = startZone + i;
                if (zone > MAX_ZONES) return;
                teleportToZone(player, zone);
                return;
            }
        }
    }

    private void teleportToZone(Player player, int zone) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int required = plugin.getZoneManager().getZoneRequirement(zone);

        if (data.getLevel() < required) {
            player.sendMessage("§7[§e!§7] §cYou need to be level §6" + required + " §cto teleport to zone " + zone + "!");
            return;
        }

        if (!plugin.getFastTPManager().hasLocation(zone)) {
            player.sendMessage("§cNo teleport location set for zone " + zone + "!");
            return;
        }

        player.closeInventory();
        player.teleport(plugin.getFastTPManager().getLocation(zone));
        plugin.getCollectionLogManager().discoverMine(player, zone);
        player.sendMessage("§7[§e!§7] §aTeleported to zone " + zone + "!");
    }
}
