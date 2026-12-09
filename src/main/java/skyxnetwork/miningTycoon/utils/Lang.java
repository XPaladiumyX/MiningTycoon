package skyxnetwork.miningTycoon.utils;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import skyxnetwork.miningTycoon.MiningTycoon;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Small message catalogue for the Bedrock forms and new commands.
 *
 * <p>English is the fallback. French is selected when the server language is
 * {@code fr} or {@code auto} with a French client. Server owners can override
 * either file in {@code plugins/MiningTycoon/lang/}.</p>
 */
public class Lang {

    private static final int PACKAGED_LANG_VERSION = 6;

    private final MiningTycoon plugin;
    private final YamlConfiguration english;
    private final YamlConfiguration french;

    public Lang(MiningTycoon plugin) {
        this.plugin = plugin;
        saveDefaults();
        this.english = load("en");
        this.french = load("fr");
    }

    public String get(Player player, String key, Object... arguments) {
        YamlConfiguration selected = useFrench(player) ? french : english;
        String value = selected.getString(key);
        if (value == null) {
            value = english.getString(key, key);
        }
        return arguments.length == 0 ? value : String.format(value, arguments);
    }

    public String get(String key, Object... arguments) {
        String value = english.getString(key, key);
        return arguments.length == 0 ? value : String.format(value, arguments);
    }

    private boolean useFrench(Player player) {
        String configured = plugin.getConfig().getString("settings.language", "en");
        if (configured.equalsIgnoreCase("fr")) {
            return true;
        }
        if (configured.equalsIgnoreCase("en")) {
            return false;
        }
        // "auto" (or any unknown value): follow the client locale.
        return player != null && player.getLocale().toLowerCase().startsWith("fr");
    }

    /**
     * Copies packaged language files on first start. When the packaged
     * {@code lang-version} is newer, the file is replaced so a plugin update
     * can ship new colours/keys; administrators should re-apply overrides
     * after a language-version bump.
     */
    public void saveDefaults() {
        for (String code : new String[]{"en", "fr"}) {
            File target = new File(plugin.getDataFolder(), "lang/" + code + ".yml");
            int installedVersion = target.exists()
                    ? YamlConfiguration.loadConfiguration(target).getInt("lang-version", 1)
                    : 0;
            if (installedVersion >= PACKAGED_LANG_VERSION) {
                continue;
            }
            File parent = target.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            plugin.saveResource("lang/" + code + ".yml", true);
            if (installedVersion > 0) {
                plugin.getLogger().info("Updated packaged lang/" + code + ".yml to version "
                        + PACKAGED_LANG_VERSION + " (previous overrides were replaced).");
            }
        }
    }

    private YamlConfiguration load(String code) {
        File override = new File(plugin.getDataFolder(), "lang/" + code + ".yml");
        if (override.exists()) {
            return YamlConfiguration.loadConfiguration(override);
        }

        InputStream stream = plugin.getResource("lang/" + code + ".yml");
        if (stream == null) {
            return new YamlConfiguration();
        }
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return YamlConfiguration.loadConfiguration(reader);
        } catch (Exception exception) {
            plugin.getLogger().warning("Could not load lang/" + code + ".yml: " + exception.getMessage());
            return new YamlConfiguration();
        }
    }
}
