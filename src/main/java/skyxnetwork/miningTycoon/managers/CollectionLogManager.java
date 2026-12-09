package skyxnetwork.miningTycoon.managers;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.ActionBarUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tracks the player's collection: 40 mines, pickaxes, armor pieces/sets and pets.
 * Discovery is account-persistent and intentionally has no gameplay power.
 */
public class CollectionLogManager {

    private final MiningTycoon plugin;
    private final List<ArmorSet> armorSets = new ArrayList<>();
    private final Map<String, ArmorSet> armorSetByPiece = new HashMap<>();

    public CollectionLogManager(MiningTycoon plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        armorSets.clear();
        armorSetByPiece.clear();
        List<String> ids = new ArrayList<>(plugin.getItemManager().getAllArmorIds());
        for (int i = 0; i < ids.size(); i += 3) {
            List<String> pieces = new ArrayList<>(ids.subList(i, Math.min(i + 3, ids.size())));
            if (pieces.isEmpty()) {
                continue;
            }
            String firstId = pieces.get(0);
            ItemStack first = plugin.getItemManager().getArmor(firstId);
            String name = first != null && first.hasItemMeta() && first.getItemMeta().hasDisplayName()
                    ? ChatColor.stripColor(first.getItemMeta().getDisplayName())
                    : "Armor Set " + (armorSets.size() + 1);
            name = name.replaceAll("(?i)\\s+(chestguard|chestplate|vest|leggings|workpants|pants|boots|greaves|helmet)$", "").trim();
            if (name.isBlank()) {
                name = "Armor Set " + (armorSets.size() + 1);
            }
            String color = armorColor(first);
            ArmorSet set = new ArmorSet(firstId, name, pieces, color);
            armorSets.add(set);
            for (String piece : pieces) {
                armorSetByPiece.put(piece, set);
            }
        }
    }

    public void scanInventory(Player player) {
        int discovered = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            discovered += discoverItem(player, item);
        }
        for (ItemStack item : player.getInventory().getArmorContents()) {
            discovered += discoverItem(player, item);
        }
        discovered += discoverItem(player, player.getInventory().getItemInOffHand());
        if (discovered > 0) {
            ActionBarUtil.sendActionBar(player, "§dCollection §8» §f+" + discovered
                    + " entr" + (discovered == 1 ? "y" : "ies") + " §7discovered");
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4f, 1.7f);
        }
    }

    public void scanEquipment(Player player) {
        discoverItem(player, player.getInventory().getItemInMainHand());
        discoverItem(player, player.getInventory().getHelmet());
        discoverItem(player, player.getInventory().getChestplate());
        discoverItem(player, player.getInventory().getLeggings());
        discoverItem(player, player.getInventory().getBoots());
    }

    private int discoverItem(Player player, ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return 0;
        }
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        String pickaxe = plugin.getItemManager().getPickaxeId(item);
        if (pickaxe != null && data.discoverPickaxe(pickaxe)) {
            notifyDiscovery(player, "Pickaxe: " + prettyItemName(item));
            return 1;
        }
        String armor = plugin.getItemManager().getArmorId(item);
        if (armor != null && data.discoverArmor(armor)) {
            ArmorSet set = armorSetByPiece.get(armor);
            String label = set != null ? "Armor: " + set.name() : "Armor piece";
            notifyDiscovery(player, label);
            return 1;
        }
        String pet = plugin.getItemManager().getPetId(item);
        if (pet != null && data.discoverPet(pet)) {
            notifyDiscovery(player, "Pet: " + prettyItemName(item));
            return 1;
        }
        return 0;
    }

    public boolean discoverMine(Player player, int zone) {
        if (zone <= 0 || zone > 40) {
            return false;
        }
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data.discoverMine(zone)) {
            notifyDiscovery(player, "Mine: " + getMineName(zone));
            return true;
        }
        return false;
    }

    public boolean isMineDiscovered(PlayerData data, int zone) {
        return data.getDiscoveredMines().contains(zone);
    }

    public boolean isPickaxeDiscovered(PlayerData data, String id) {
        return data.getDiscoveredPickaxes().contains(id);
    }

    public boolean isArmorDiscovered(PlayerData data, String id) {
        return data.getDiscoveredArmor().contains(id);
    }

    public boolean isPetDiscovered(PlayerData data, String id) {
        return data.getDiscoveredPets().contains(id);
    }

    public Progress getProgress(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int completeSets = 0;
        for (ArmorSet set : armorSets) {
            if (set.isComplete(data)) {
                completeSets++;
            }
        }
        return new Progress(
                data.getDiscoveredMines().size(), 40,
                data.getDiscoveredPickaxes().size(), plugin.getItemManager().getAllPickaxeIds().size(),
                completeSets, armorSets.size(),
                data.getDiscoveredPets().size(), plugin.getItemManager().getAllPetIds().size(),
                data.getDiscoveredArmor().size(), plugin.getItemManager().getAllArmorIds().size()
        );
    }

    public List<ArmorSet> getArmorSets() {
        return new ArrayList<>(armorSets);
    }

    public ArmorSet getArmorSet(String pieceId) {
        return armorSetByPiece.get(pieceId);
    }

    public String getMineName(int zone) {
        FastTPManager.ZoneEntry entry = plugin.getFastTPManager().getZoneEntry(zone);
        if (entry == null || entry.block == null) {
            return "Mine " + zone;
        }
        String[] parts = entry.block.name().toLowerCase().split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return "Mine " + zone + ", " + builder;
    }

    public Material getMineIcon(int zone) {
        FastTPManager.ZoneEntry entry = plugin.getFastTPManager().getZoneEntry(zone);
        return entry != null && entry.block != null ? entry.block : Material.COAL_ORE;
    }

    public String prettyItemName(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return "Unknown";
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return "Unknown";
        }
        return ChatColor.stripColor(meta.getDisplayName());
    }

    private void notifyDiscovery(Player player, String label) {
        Progress progress = getProgress(player);
        ActionBarUtil.sendActionBar(player, "§dCollection §8» §f" + label
                + " §7(§e" + progress.totalDiscovered() + "§7/§e" + progress.totalEntries() + "§7)");
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.25f, 2.0f);
    }

    private String armorColor(ItemStack item) {
        if (item == null || !(item.getItemMeta() instanceof LeatherArmorMeta meta)) {
            return "default";
        }
        org.bukkit.Color color = meta.getColor();
        return color.getRed() + "," + color.getGreen() + "," + color.getBlue();
    }

    public record Progress(
            int mines, int minesTotal,
            int pickaxes, int pickaxesTotal,
            int armorSets, int armorSetsTotal,
            int pets, int petsTotal,
            int armorPieces, int armorPiecesTotal
    ) {
        public int totalDiscovered() {
            return mines + pickaxes + armorSets + pets;
        }

        public int totalEntries() {
            return minesTotal + pickaxesTotal + armorSetsTotal + petsTotal;
        }

        public String summary() {
            return "Mines " + mines + "/" + minesTotal
                    + " | Pickaxes " + pickaxes + "/" + pickaxesTotal
                    + " | Sets " + armorSets + "/" + armorSetsTotal
                    + " | Pets " + pets + "/" + petsTotal;
        }
    }

    public static class ArmorSet {
        private final String key;
        private final String name;
        private final List<String> pieces;
        private final String color;

        public ArmorSet(String key, String name, List<String> pieces, String color) {
            this.key = key;
            this.name = name;
            this.pieces = new ArrayList<>(pieces);
            this.color = color;
        }

        public String key() {
            return key;
        }

        public String name() {
            return name;
        }

        public List<String> pieces() {
            return new ArrayList<>(pieces);
        }

        public String color() {
            return color;
        }

        public int owned(PlayerData data) {
            int count = 0;
            for (String piece : pieces) {
                if (data.getDiscoveredArmor().contains(piece)) {
                    count++;
                }
            }
            return count;
        }

        public boolean isComplete(PlayerData data) {
            return !pieces.isEmpty() && owned(data) == pieces.size();
        }
    }
}
