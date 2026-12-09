package skyxnetwork.miningTycoon.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;

public class DailyContractCommand implements CommandExecutor {

    private final MiningTycoon plugin;

    public DailyContractCommand(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command!");
            return true;
        }
        if (!plugin.getDailyContractManager().isEnabled()) {
            player.sendMessage("§cDaily contracts are currently disabled.");
            return true;
        }
        if (plugin.getBedrockSupport() != null
                && plugin.getBedrockSupport().isBedrock(player)
                && plugin.getBedrockSupport().openContracts(player)) {
            return true;
        }
        plugin.getDailyContractGUI().open(player);
        return true;
    }
}
