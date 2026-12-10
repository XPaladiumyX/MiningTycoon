package skyxnetwork.miningTycoon.bedrock;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.utils.Lang;

/**
 * Optional bridge to Floodgate. The class itself intentionally has no direct
 * Floodgate imports so it can load on servers where Floodgate is absent.
 */
public class BedrockSupport {

    private final MiningTycoon plugin;
    private final Lang lang;
    private final BedrockFormService forms;

    public BedrockSupport(MiningTycoon plugin) {
        this.plugin = plugin;
        this.lang = new Lang(plugin);
        this.lang.saveDefaults();

        BedrockFormService created = null;
        if (Bukkit.getPluginManager().getPlugin("floodgate") != null) {
            try {
                created = new BedrockFormService(plugin);
                plugin.getLogger().info("Floodgate Bedrock forms enabled.");
            } catch (Throwable throwable) {
                plugin.getLogger().warning("Floodgate is installed but its form API is unavailable: "
                        + throwable.getClass().getSimpleName() + ". Bedrock players will use chest GUIs.");
            }
        } else {
            plugin.getLogger().info("Floodgate not found; Bedrock forms are disabled.");
        }
        this.forms = created;
    }

    public boolean isBedrock(Player player) {
        if (forms == null) {
            return false;
        }
        try {
            return forms.isBedrock(player);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public void reloadShopCatalog() {
        if (forms != null) {
            forms.reloadShopCatalog();
        }
    }

    public boolean openMainMenu(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openMainMenu(player);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock main form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openShop(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openShop(player, 0);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock shop form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openPets(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openPets(player, 0);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock pets form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openArmor(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openArmor(player, 0);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock armor form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openFastTravel(Player player, int page) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openFastTravel(player, page);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock fast-travel form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openPrestige(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openPrestige(player);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock prestige form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openLeaderboard(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openLeaderboard(player);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock leaderboard form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openMastery(Player player, int page) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openMastery(player, page);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock mine-mastery form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openMyStats(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openMyStats(player);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock My Stats form for "
                    + player.getName() + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openRebirthForge(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openRebirthForge(player);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock Rebirth Forge for "
                    + player.getName() + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openZentiumShop(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openZentiumShop(player);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock Zentium shop for "
                    + player.getName() + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openPetLevels(Player player, int page) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openPetLevels(player, page);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock pet-level form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openPickaxeSpecialization(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openPickaxeSpecialization(player);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock specialization form for "
                    + player.getName() + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openContracts(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openContracts(player);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock daily-contract form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public boolean openCollection(Player player) {
        if (!isBedrock(player)) {
            return false;
        }
        try {
            forms.openCollection(player);
            return true;
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not open the Bedrock collection form for " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
            return false;
        }
    }

    public Lang lang() {
        return lang;
    }
}
