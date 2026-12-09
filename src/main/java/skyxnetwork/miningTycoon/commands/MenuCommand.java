package skyxnetwork.miningTycoon.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;

public class MenuCommand implements CommandExecutor {

    private final MiningTycoon plugin;

    private static final String MENU_NAME = "menu";

    public MenuCommand(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command!");
            return true;
        }

        // Bedrock players get a native form; Java players keep DeluxeMenus.
        if (plugin.getBedrockSupport() != null && plugin.getBedrockSupport().isBedrock(player)) {
            if (plugin.getBedrockSupport().openMainMenu(player)) {
                return true;
            }
        }

        if (Bukkit.getPluginManager().getPlugin("DeluxeMenus") != null) {
            player.performCommand("dm open " + MENU_NAME);
            return true;
        }

        plugin.getNativeMenuGUI().open(player);
        return true;
    }
}
