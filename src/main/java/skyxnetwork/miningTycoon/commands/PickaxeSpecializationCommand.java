package skyxnetwork.miningTycoon.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import skyxnetwork.miningTycoon.MiningTycoon;

public class PickaxeSpecializationCommand implements CommandExecutor {

    private final MiningTycoon plugin;

    public PickaxeSpecializationCommand(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command!");
            return true;
        }
        if (!plugin.getPickaxeSpecializationManager().isEnabled()) {
            player.sendMessage("§cPickaxe specializations are currently disabled.");
            return true;
        }
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (plugin.getItemManager().getPickaxeId(tool) == null) {
            player.sendMessage("§cHold a MiningTycoon pickaxe in your main hand.");
            return true;
        }
        if (plugin.getBedrockSupport() != null
                && plugin.getBedrockSupport().isBedrock(player)
                && plugin.getBedrockSupport().openPickaxeSpecialization(player)) {
            return true;
        }
        plugin.getPickaxeSpecializationGUI().open(player);
        return true;
    }
}
