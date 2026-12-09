package skyxnetwork.miningTycoon.bedrock;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.ModalForm;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.floodgate.api.FloodgateApi;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.managers.FastTPManager;
import skyxnetwork.miningTycoon.managers.PrestigePortalManager;
import skyxnetwork.miningTycoon.utils.ColorUtil;
import skyxnetwork.miningTycoon.utils.Lang;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Native Bedrock forms backed by Floodgate + the Cumulus version shipped with
 * Floodgate 2.2.5.
 *
 * <p>The class directly references Floodgate/Cumulus classes and is only
 * instantiated when Floodgate is present. The API-calling methods are guarded
 * with {@code Throwable} so a broken/older Floodgate cannot take the server
 * down.</p>
 */
public class BedrockFormService {

    private static final int MAX_ZONES = 40;

    private final MiningTycoon plugin;
    private final Lang lang;

    public BedrockFormService(MiningTycoon plugin) {
        this.plugin = plugin;
        this.lang = new Lang(plugin);
    }

    public boolean isBedrock(Player player) {
        try {
            return FloodgateApi.getInstance().isFloodgatePlayer(player.getUniqueId());
        } catch (Throwable ignored) {
            return player.getUniqueId().toString().startsWith("00000000-0000-0000-0009");
        }
    }

    public void openMainMenu(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<Runnable> actions = new ArrayList<>();

        String content = tr(player, "menu.content",
                String.valueOf(data.getLevel()),
                NumberFormatter.format(data.getExperience()),
                NumberFormatter.format(data.getExperienceNeeded()),
                String.valueOf(data.getPrestige()),
                String.valueOf(data.getRebirthPoints()));

        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "menu.title"))
                .content(content);
        add(form, actions, tr(player, "menu.stats"), () -> openStats(player));
        add(form, actions, tr(player, "menu.fasttp"), () -> openFastTravel(player, 0));
        add(form, actions, tr(player, "menu.shop"), () -> runCommand(player, "shop"));
        add(form, actions, tr(player, "menu.pets"), () -> runCommand(player, "pets"));
        add(form, actions, tr(player, "menu.armor"), () -> runCommand(player, "armor"));
        add(form, actions, tr(player, "menu.prestige"), () -> openPrestige(player));
        add(form, actions, tr(player, "menu.leaderboard"), () -> openLeaderboard(player));
        add(form, actions, tr(player, "menu.settings"), () -> openSettings(player));
        add(form, actions, tr(player, "menu.help"), () -> openHelp(player));
        add(form, actions, tr(player, "menu.lobby"), () -> runCommand(player, "lobby"));
        add(form, actions, tr(player, "menu.visibility"), () -> runCommand(player, "playerhide"));
        add(form, actions, tr(player, "menu.close"), null);

        handler(form, actions);
        send(player, form.build());
    }

    public void openStats(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<Runnable> actions = new ArrayList<>();
        double percent = data.getExperienceNeeded() <= 0 ? 0
                : (data.getExperience() / data.getExperienceNeeded()) * 100;

        String content = tr(player, "stats.content",
                player.getName(),
                String.valueOf(data.getLevel()),
                String.valueOf(plugin.getConfig().getInt("settings.max-level", 2100)),
                NumberFormatter.format(data.getExperience()),
                NumberFormatter.format(data.getExperienceNeeded()),
                String.valueOf(Math.max(0, Math.min(100, (int) percent))),
                String.valueOf(data.getPrestige()),
                String.valueOf(data.getRebirthPoints()),
                data.getExpMultiplierDisplay(),
                plugin.getAfkManager().getFormattedAfkTime(player.getUniqueId()),
                NumberFormatter.format(data.getTotalMoneyEarned()),
                NumberFormatter.format(plugin.getEconomyManager().getBalance(player)));

        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "stats.title"))
                .content(content);
        add(form, actions, tr(player, "menu.fasttp"), () -> openFastTravel(player, 0));
        add(form, actions, tr(player, "menu.prestige"), () -> openPrestige(player));
        add(form, actions, tr(player, "menu.back"), () -> openMainMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    public void openFastTravel(Player player, int requestedPage) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int perPage = Math.max(4, Math.min(12, plugin.getConfig().getInt("bedrock.zones-per-page", 8)));
        int totalPages = Math.max(1, (int) Math.ceil(MAX_ZONES / (double) perPage));
        int page = Math.max(0, Math.min(totalPages - 1, requestedPage));
        List<Runnable> actions = new ArrayList<>();

        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "fasttp.title", String.valueOf(page + 1), String.valueOf(totalPages)))
                .content(tr(player, "fasttp.content"));

        int start = page * perPage + 1;
        int end = Math.min(MAX_ZONES, start + perPage - 1);
        for (int zone = start; zone <= end; zone++) {
            final int zoneNumber = zone;
            int requirement = plugin.getZoneManager().getZoneRequirement(zone);
            boolean locked = requirement > 0 && data.getLevel() < requirement;
            String zoneName = zoneName(zone);

            String label = locked
                    ? tr(player, "fasttp.locked", String.valueOf(requirement))
                    : tr(player, "fasttp.zone", zoneName, String.valueOf(requirement));
            form.button(label);
            actions.add(locked ? null : () -> {
                player.closeInventory();
                player.performCommand("fasttp zone " + zoneNumber);
            });
        }

        if (page > 0) {
            final int previous = page - 1;
            add(form, actions, tr(player, "fasttp.previous"), () -> openFastTravel(player, previous));
        }
        if (page < totalPages - 1) {
            final int following = page + 1;
            add(form, actions, tr(player, "fasttp.next"), () -> openFastTravel(player, following));
        }
        add(form, actions, tr(player, "menu.back"), () -> openMainMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    public void openPrestige(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        PrestigePortalManager.PrestigePortal portal =
                plugin.getPrestigePortalManager().getPortalAtLocation(player.getLocation());
        List<Runnable> actions = new ArrayList<>();

        String status;
        if (portal == null) {
            status = tr(player, "prestige.not_in_portal", portalSummary());
        } else if (plugin.getPrestigePortalManager().canPrestige(player, portal)) {
            status = tr(player, "prestige.portal_ready", String.valueOf(portal.getLevelRequirement()));
        } else {
            status = tr(player, "prestige.portal_locked", String.valueOf(portal.getLevelRequirement()));
        }

        String content = tr(player, "prestige.content",
                String.valueOf(data.getLevel()),
                String.valueOf(data.getPrestige()),
                String.valueOf(data.getRebirthPoints()),
                status);

        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "prestige.title"))
                .content(content);

        if (portal != null && plugin.getPrestigePortalManager().canPrestige(player, portal)) {
            final String portalType = portal.getType();
            add(form, actions, tr(player, "prestige.confirm"), () -> openPrestigeConfirm(player, portalType));
        }
        add(form, actions, tr(player, "menu.back"), () -> openMainMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    private void openPrestigeConfirm(Player player, String portalType) {
        ModalForm form = ModalForm.builder()
                .title(tr(player, "prestige.confirm_title"))
                .content(tr(player, "prestige.confirm_content"))
                .button1(tr(player, "prestige.yes"))
                .button2(tr(player, "prestige.no"))
                .validResultHandler(response -> {
                    if (response.clickedFirst()) {
                        next(() -> plugin.getPrestigePortalManager().executePrestige(player, portalType));
                    } else {
                        next(() -> openPrestige(player));
                    }
                })
                .closedOrInvalidResultHandler(() -> next(() -> openPrestige(player)))
                .build();
        send(player, form);
    }

    public void openSettings(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<Runnable> actions = new ArrayList<>();
        String content = tr(player, "settings.content",
                tr(player, data.isDropMessagesEnabled() ? "settings.enabled" : "settings.disabled"),
                tr(player, data.isLevelUpSoundEnabled() ? "settings.enabled" : "settings.disabled"));

        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "settings.title"))
                .content(content);
        add(form, actions, tr(player, "settings.toggle_drops") + " (" + tr(player,
                        data.isDropMessagesEnabled() ? "settings.enabled" : "settings.disabled") + ")",
                () -> {
                    data.setDropMessagesEnabled(!data.isDropMessagesEnabled());
                    openSettings(player);
                });
        add(form, actions, tr(player, "settings.toggle_sound") + " (" + tr(player,
                        data.isLevelUpSoundEnabled() ? "settings.enabled" : "settings.disabled") + ")",
                () -> {
                    data.setLevelUpSoundEnabled(!data.isLevelUpSoundEnabled());
                    openSettings(player);
                });
        add(form, actions, tr(player, "menu.back"), () -> openMainMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    public void openLeaderboard(Player player) {
        List<PlayerData> top = new ArrayList<>(plugin.getPlayerDataManager().getAllPlayerData().values());
        top.sort(Comparator.comparingInt(PlayerData::getLevel).reversed());

        StringBuilder lines = new StringBuilder();
        int position = 1;
        for (PlayerData data : top) {
            if (position > 10) {
                break;
            }
            OfflinePlayer offline = Bukkit.getOfflinePlayer(data.getUuid());
            String name = offline.getName();
            if (name == null) {
                name = plugin.getAfkManager().getPlayerName(data.getUuid());
            }
            lines.append(position).append(". ").append(name)
                    .append(" - Lv ").append(data.getLevel()).append('\n');
            position++;
        }
        if (lines.length() == 0) {
            lines.append("-");
        }

        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "leaderboard.title"))
                .content(tr(player, "leaderboard.content", lines.toString()));
        add(form, actions, tr(player, "menu.back"), () -> openMainMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    public void openHelp(Player player) {
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "help.title"))
                .content(tr(player, "help.content"));
        add(form, actions, tr(player, "menu.back"), () -> openMainMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private void add(SimpleForm.Builder form, List<Runnable> actions, String label, Runnable action) {
        form.button(label);
        actions.add(action);
    }

    private void handler(SimpleForm.Builder form, List<Runnable> actions) {
        form.validResultHandler(response -> {
            int index = response.clickedButtonId();
            if (index < 0 || index >= actions.size()) {
                return;
            }
            Runnable action = actions.get(index);
            if (action != null) {
                next(action);
            }
        });
    }

    private void runCommand(Player player, String command) {
        player.closeInventory();
        player.performCommand(command);
    }

    private String portalSummary() {
        StringBuilder builder = new StringBuilder();
        int count = 0;
        for (PrestigePortalManager.PrestigePortal portal : plugin.getPrestigePortalManager().getPortals().values()) {
            if (count > 0) {
                builder.append(", ");
            }
            builder.append("Lv ").append(portal.getLevelRequirement());
            count++;
            if (count >= 5) {
                break;
            }
        }
        return builder.length() == 0 ? "-" : builder.toString();
    }

    private String zoneName(int zone) {
        FastTPManager.ZoneEntry entry = plugin.getFastTPManager().getZoneEntry(zone);
        if (entry == null || entry.block == null) {
            return "Zone " + zone;
        }
        String[] parts = entry.block.name().toLowerCase().split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return builder.toString();
    }

    private String tr(Player player, String key, Object... arguments) {
        return ColorUtil.stripColor(lang.get(player, key, arguments));
    }

    private void send(Player player, org.geysermc.cumulus.form.Form form) {
        if (!plugin.getConfig().getBoolean("bedrock.use-forms", true)) {
            return;
        }
        try {
            boolean sent = FloodgateApi.getInstance().sendForm(player.getUniqueId(), form);
            if (!sent) {
                plugin.getLogger().warning("Floodgate refused to send a form to " + player.getName());
            }
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Could not send a Bedrock form to " + player.getName()
                    + ": " + throwable.getClass().getSimpleName());
        }
    }

    private void next(Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }
}
