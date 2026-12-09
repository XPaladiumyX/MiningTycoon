package skyxnetwork.miningTycoon.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import skyxnetwork.miningTycoon.MiningTycoon;

/**
 * Keeps the Haste set bonus active while the matching armor pieces are worn.
 * Existing stronger Haste effects are never downgraded.
 */
public class ArmorSetBonusTask extends BukkitRunnable {

    private final MiningTycoon plugin;

    public ArmorSetBonusTask(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        if (!plugin.getArmorSetBonusManager().isEnabled()) {
            return;
        }
        String worldName = plugin.getConfig().getString("settings.world-name", "mining_tycoon");
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.getWorld().getName().equals(worldName)) {
                continue;
            }
            int hasteLevel = plugin.getArmorSetBonusManager().getHasteLevel(player);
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
