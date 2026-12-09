package skyxnetwork.miningTycoon.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.ConfigUtil;

/**
 * Updates the vanilla level/EXP bar and catches up level-ups for online players.
 * Offline data is intentionally not touched here; it is saved on quit/autosave.
 */
public class LevelCheckTask extends BukkitRunnable {

    private final MiningTycoon plugin;

    public LevelCheckTask(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        int maxLevel = ConfigUtil.getMaxLevel(plugin);

        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
            if (data.getLevel() < maxLevel && data.getExperience() >= data.getExperienceNeeded()) {
                plugin.getPlayerDataManager().checkLevelUp(player);
            }
            updateExperienceBar(player, data);
        }
    }

    private void updateExperienceBar(Player player, PlayerData data) {
        player.setLevel(data.getLevel());

        double progress = data.getExperience() / Math.max(1.0, data.getExperienceNeeded());
        progress = Math.max(0.0, Math.min(1.0, progress));
        player.setExp((float) progress);
    }
}
