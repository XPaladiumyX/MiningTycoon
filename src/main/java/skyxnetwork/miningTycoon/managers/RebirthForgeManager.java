package skyxnetwork.miningTycoon.managers;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.List;

/**
 * Rebirth fragment rewards and the Rebirth Forge recipes. Fragments replace the
 * old diamond item reward and are used to craft the Ascendant Pickaxe or
 * permanent Rebirth Cores.
 */
public class RebirthForgeManager {

    public static final int MAX_CORES = 5;
    public static final int PICKAXE_FRAGMENTS = 30;
    public static final long PICKAXE_COINS = 1_000_000_000L;
    public static final int CORE_FRAGMENTS = 8;
    public static final long CORE_COINS = 250_000_000L;
    public static final double CORE_BONUS = 0.02;

    public enum Result {
        SUCCESS,
        MAXED,
        NO_FRAGMENTS,
        NO_PICKAXE,
        NO_COINS,
        UNAVAILABLE
    }

    private final MiningTycoon plugin;
    private final NamespacedKey fragmentKey;

    public RebirthForgeManager(MiningTycoon plugin) {
        this.plugin = plugin;
        this.fragmentKey = new NamespacedKey(plugin, "rebirth_fragment");
    }

    public ItemStack createFragment(int amount) {
        ItemStack item = new ItemStack(Material.ECHO_SHARD, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§5§lRebirth Fragment");
            meta.setLore(List.of(
                    "§7Used in the Rebirth Forge.",
                    "§7Craft endgame gear and permanent cores.",
                    "",
                    "§8Dropped by rebirth portals."
            ));
            meta.getPersistentDataContainer().set(fragmentKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isFragment(ItemStack item) {
        return item != null
                && item.getType() == Material.ECHO_SHARD
                && item.hasItemMeta()
                && item.getItemMeta() != null
                && item.getItemMeta().getPersistentDataContainer()
                .has(fragmentKey, PersistentDataType.BYTE);
    }

    public int countFragments(Player player) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (isFragment(item)) {
                total += item.getAmount();
            }
        }
        return total;
    }

    public void removeFragments(Player player, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int slot = 0; slot < contents.length && remaining > 0; slot++) {
            ItemStack item = contents[slot];
            if (!isFragment(item)) {
                continue;
            }
            int take = Math.min(remaining, item.getAmount());
            remaining -= take;
            if (take >= item.getAmount()) {
                player.getInventory().setItem(slot, new ItemStack(Material.AIR));
            } else {
                item.setAmount(item.getAmount() - take);
                player.getInventory().setItem(slot, item);
            }
        }
    }

    public void giveFragments(Player player, int amount) {
        int remaining = amount;
        while (remaining > 0) {
            int stack = Math.min(64, remaining);
            ItemStack item = createFragment(stack);
            remaining -= stack;
            var leftover = player.getInventory().addItem(item);
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
    }

    public int getConfiguredFragments(int rebirthNumber) {
        String base = "prestige.rebirth_" + rebirthNumber + ".rewards.";
        int fragments = plugin.getConfig().getInt(base + "fragments",
                plugin.getConfig().getInt(base + "diamonds", 0));
        return Math.max(0, fragments);
    }

    public void grantRebirthFragments(Player player, int rebirthNumber, int amount) {
        if (amount <= 0) {
            return;
        }
        giveFragments(player, amount);
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        data.markFragmentRebirth(rebirthNumber);
        plugin.getDataStorage().savePlayerData(player.getUniqueId(), data);
    }

    /**
     * Players who completed rebirths before fragments existed receive the new
     * reward once. This keeps veteran top players able to use the forge.
     */
    public void grantRetroactiveFragments(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        boolean granted = false;
        for (int rebirth = 1; rebirth <= 5; rebirth++) {
            if (!data.isRebirthCompleted(rebirth) || data.isFragmentRebirthGranted(rebirth)) {
                continue;
            }
            int amount = getConfiguredFragments(rebirth);
            if (amount > 0) {
                giveFragments(player, amount);
                granted = true;
            }
            data.markFragmentRebirth(rebirth);
        }
        if (granted) {
            plugin.getDataStorage().savePlayerData(player.getUniqueId(), data);
        }
    }

    public int getCores(PlayerData data) {
        return Math.max(0, Math.min(MAX_CORES, data.getRebirthCores()));
    }

    public double getCoreExpBonus(PlayerData data) {
        return getCores(data) * CORE_BONUS;
    }

    public double getCoreCoinBonus(PlayerData data) {
        return getCores(data) * CORE_BONUS;
    }

    public Result canCraftPickaxe(Player player) {
        if (countFragments(player) < PICKAXE_FRAGMENTS) {
            return Result.NO_FRAGMENTS;
        }
        if (!hasOmniscient(player)) {
            return Result.NO_PICKAXE;
        }
        if (plugin.getEconomyManager().isEnabled()
                && plugin.getEconomyManager().getBalance(player) < PICKAXE_COINS) {
            return Result.NO_COINS;
        }
        if (plugin.getItemManager().getPickaxe("ascendant_pickaxe") == null) {
            return Result.UNAVAILABLE;
        }
        return Result.SUCCESS;
    }

    public Result craftPickaxe(Player player) {
        Result check = canCraftPickaxe(player);
        if (check != Result.SUCCESS) {
            return check;
        }
        if (plugin.getEconomyManager().isEnabled()
                && !plugin.getEconomyManager().takeMoney(player, PICKAXE_COINS)) {
            return Result.NO_COINS;
        }
        removeFragments(player, PICKAXE_FRAGMENTS);
        removeOmniscient(player);
        ItemStack reward = plugin.getItemManager().getPickaxe("ascendant_pickaxe");
        if (reward == null) {
            return Result.UNAVAILABLE;
        }
        var leftover = player.getInventory().addItem(reward);
        for (ItemStack drop : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
        return Result.SUCCESS;
    }

    public Result canCraftCore(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (getCores(data) >= MAX_CORES) {
            return Result.MAXED;
        }
        if (countFragments(player) < CORE_FRAGMENTS) {
            return Result.NO_FRAGMENTS;
        }
        if (plugin.getEconomyManager().isEnabled()
                && plugin.getEconomyManager().getBalance(player) < CORE_COINS) {
            return Result.NO_COINS;
        }
        return Result.SUCCESS;
    }

    public Result craftCore(Player player) {
        Result check = canCraftCore(player);
        if (check != Result.SUCCESS) {
            return check;
        }
        if (plugin.getEconomyManager().isEnabled()
                && !plugin.getEconomyManager().takeMoney(player, CORE_COINS)) {
            return Result.NO_COINS;
        }
        removeFragments(player, CORE_FRAGMENTS);
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int rank = data.addRebirthCore();
        plugin.getDataStorage().savePlayerData(player.getUniqueId(), data);
        return Result.SUCCESS;
    }

    public String formatCoins(long amount) {
        return NumberFormatter.format(amount);
    }

    private boolean hasOmniscient(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && "omniscient".equals(plugin.getItemManager().getPickaxeId(item))) {
                return true;
            }
        }
        return false;
    }

    private void removeOmniscient(Player player) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack item = contents[slot];
            if (item == null || !"omniscient".equals(plugin.getItemManager().getPickaxeId(item))) {
                continue;
            }
            if (item.getAmount() > 1) {
                item.setAmount(item.getAmount() - 1);
                player.getInventory().setItem(slot, item);
            } else {
                player.getInventory().setItem(slot, new ItemStack(Material.AIR));
            }
            return;
        }
    }
}
