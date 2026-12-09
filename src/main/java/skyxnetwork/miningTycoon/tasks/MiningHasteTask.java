package skyxnetwork.miningTycoon.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import skyxnetwork.miningTycoon.MiningTycoon;

/**
 * Keeps permanent Haste sources active. Armor set Haste and Velocity's
 * no-enchant Haste are added together, while temporary pickaxe Haste procs
 * are handled in the block break listener on top of this baseline.
 */
public class MiningHasteTask extends BukkitRunnable {

    private final MiningTycoon plugin;

    public MiningHasteTask(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        String worldName = plugin.getConfig().getString("settings.world-name", "mining_tycoon");
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.getWorld().getName().equals(worldName)) {
                continue;
            }
            ItemStack tool = player.getInventory().getItemInMainHand();
            int permanent = plugin.getMiningBonusManager()
                    .getPermanentHasteLevel(player, tool);
            if (permanent <= 0) {
                continue;
            }
            int amplifier = Math.min(3, permanent - 1);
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
