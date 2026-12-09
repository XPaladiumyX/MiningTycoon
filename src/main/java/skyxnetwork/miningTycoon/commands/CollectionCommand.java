package skyxnetwork.miningTycoon.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;

public class CollectionCommand implements CommandExecutor {

    private final MiningTycoon plugin;

    public CollectionCommand(MiningTycoon plugin) {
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
                && plugin.getBedrockSupport().openCollection(player)) {
            return true;
        }
        plugin.getCollectionLogGUI().openMain(player);
        return true;
    }
}
