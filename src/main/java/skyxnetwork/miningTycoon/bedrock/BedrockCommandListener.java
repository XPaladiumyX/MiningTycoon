package skyxnetwork.miningTycoon.bedrock;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import skyxnetwork.miningTycoon.MiningTycoon;

import java.util.Locale;

/**
 * Redirects the DeluxeMenus shop/pets/armor commands to native Bedrock forms.
 * The chest GUI page buttons are known to close the container on Geyser.
 */
public class BedrockCommandListener implements Listener {

    private final MiningTycoon plugin;

    public BedrockCommandListener(MiningTycoon plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getBedrockSupport().isBedrock(player)) {
            return;
        }

        String message = event.getMessage();
        if (message == null || message.length() < 2) {
            return;
        }
        String command = message.substring(1).split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        boolean handled = switch (command) {
            case "shop", "mtshop" -> plugin.getBedrockSupport().openShop(player);
            case "mtpets" -> plugin.getBedrockSupport().openPets(player);
            case "armor", "mtarmor" -> plugin.getBedrockSupport().openArmor(player);
            default -> false;
        };
        if (handled) {
            event.setCancelled(true);
        }
    }
}
