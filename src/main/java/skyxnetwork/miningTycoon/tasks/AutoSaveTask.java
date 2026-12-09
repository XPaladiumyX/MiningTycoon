package skyxnetwork.miningTycoon.tasks;

import org.bukkit.scheduler.BukkitRunnable;
import skyxnetwork.miningTycoon.MiningTycoon;

/**
 * Flushes player and AFK data periodically so a server crash only loses the
 * work done since the last interval.
 */
public class AutoSaveTask extends BukkitRunnable {

    private final MiningTycoon plugin;

    public AutoSaveTask(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        plugin.getDataStorage().saveAllDataAsync();
        plugin.getAfkManager().saveAfkDataAsync();
    }
}
