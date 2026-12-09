package skyxnetwork.miningTycoon.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;

public class PetLevelCommand implements CommandExecutor {

    private final MiningTycoon plugin;

    public PetLevelCommand(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command!");
            return true;
        }
        if (plugin.getBedrockSupport() != null
                && plugin.getBedrockSupport().isBedrock(player)
                && plugin.getBedrockSupport().openPetLevels(player, 0)) {
            return true;
        }
        plugin.getPetLevelGUI().open(player, 0);
        return true;
    }
}
