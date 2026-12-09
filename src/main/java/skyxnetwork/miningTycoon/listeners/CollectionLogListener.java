package skyxnetwork.miningTycoon.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import skyxnetwork.miningTycoon.MiningTycoon;

/**
 * Detects newly acquired/equipped collection items without requiring a relog.
 * A shop purchase is followed by an inventory click, so the scan is scheduled
 * on the next tick after the click commands have run.
 */
public class CollectionLogListener implements Listener {

    private final MiningTycoon plugin;

    public CollectionLogListener(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                plugin.getCollectionLogManager().scanInventory(player);
                plugin.getPetLevelManager().refreshInventoryLore(player);
            }
        });
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                plugin.getItemManager().stampInventory(player);
                plugin.getCollectionLogManager().scanInventory(player);
                plugin.getPetLevelManager().refreshInventoryLore(player);
            }
        });
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                plugin.getCollectionLogManager().scanEquipment(player);
                plugin.getPetLevelManager().refreshInventoryLore(player);
            }
        });
    }
}
