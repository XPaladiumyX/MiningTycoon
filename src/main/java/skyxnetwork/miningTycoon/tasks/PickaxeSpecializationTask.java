package skyxnetwork.miningTycoon.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import skyxnetwork.miningTycoon.MiningTycoon;

/**
 * Keeps the Velocity Haste bonus active while a Velocity pickaxe is held.
 * Stronger Haste sources are never downgraded.
 */
public class PickaxeSpecializationTask extends BukkitRunnable {

    private final MiningTycoon plugin;

    public PickaxeSpecializationTask(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        if (!plugin.getPickaxeSpecializationManager().isEnabled()) {
            return;
        }
        String worldName = plugin.getConfig().getString("settings.world-name", "mining_tycoon");
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.getWorld().getName().equals(worldName)) {
                continue;
            }
            ItemStack tool = player.getInventory().getItemInMainHand();
            int hasteLevel = plugin.getPickaxeSpecializationManager().getHasteLevel(tool);
            if (hasteLevel <= 0) {
                continue;
            }
            int amplifier = hasteLevel - 1;
            PotionEffect current = player.getPotionEffect(PotionEffectType.HASTE);
            if (current != null && current.getAmplifier() > amplifier) {
                continue;
            }
            int duration = current != null && current.getAmplifier() == amplifier
                    ? Math.max(60, current.getDuration()) : 60;
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.HASTE, duration, amplifier, false, false));
        }
    }
}
