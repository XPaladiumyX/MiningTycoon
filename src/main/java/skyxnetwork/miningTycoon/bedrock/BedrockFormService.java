package skyxnetwork.miningTycoon.bedrock;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.geysermc.cumulus.form.ModalForm;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.cumulus.util.FormImage;
import org.geysermc.floodgate.api.FloodgateApi;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.managers.CollectionLogManager;
import skyxnetwork.miningTycoon.managers.DailyContractManager;
import skyxnetwork.miningTycoon.managers.LeaderboardService;
import skyxnetwork.miningTycoon.managers.PlayerStatsService;
import skyxnetwork.miningTycoon.managers.PickaxeSpecializationManager;
import skyxnetwork.miningTycoon.managers.RebirthForgeManager;
import skyxnetwork.miningTycoon.managers.ZentiumShopManager;
import skyxnetwork.miningTycoon.managers.FastTPManager;
import skyxnetwork.miningTycoon.managers.PrestigePortalManager;
import skyxnetwork.miningTycoon.utils.Lang;
import skyxnetwork.miningTycoon.utils.NumberFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Native Bedrock forms backed by Floodgate + the Cumulus version shipped with
 * Floodgate 2.2.5.
 *
 * <p>Forms are grouped by category and use vanilla Bedrock item/block textures
 * as button icons. Colour codes are supported by Bedrock form text; the lang
 * files contain the actual palette.</p>
 */
public class BedrockFormService {

    private static final int MAX_ZONES = 40;

    private static final String ICON_STATS = "textures/items/spyglass";
    private static final String ICON_PRESTIGE = "textures/items/nether_star";
    private static final String ICON_LEADERBOARD = "textures/items/gold_ingot";
    private static final String ICON_FASTTP = "textures/items/ender_eye";
    private static final String ICON_SHOP = "textures/items/emerald";
    private static final String ICON_PETS = "textures/items/bone";
    private static final String ICON_PET_LEVELS = "textures/items/name_tag";
    private static final String ICON_ARMOR = "textures/items/iron_chestplate";
    private static final String ICON_SETTINGS = "textures/items/comparator";
    private static final String ICON_HELP = "textures/items/book_writable";
    private static final String ICON_LOBBY = "textures/items/compass_item";
    private static final String ICON_VISIBILITY = "textures/items/ender_pearl";
    private static final String ICON_CLOSE = "textures/blocks/barrier";
    private static final String ICON_BACK = "textures/items/arrow";
    private static final String ICON_TOGGLE_ON = "textures/items/dye_powder_lime";
    private static final String ICON_TOGGLE_OFF = "textures/items/dye_powder_red";
    private static final String ICON_PROGRESSION = "textures/items/experience_bottle";
    private static final String ICON_MINES = "textures/items/iron_pickaxe";
    private static final String ICON_MASTERY = "textures/items/diamond_pickaxe";
    private static final String ICON_WORKSHOP = "textures/items/gold_pickaxe";
    private static final String ICON_CONTRACTS = "textures/items/paper";
    private static final String ICON_SERVICES = "textures/items/lever";
    private static final String ICON_COLLECTION = "textures/items/book_normal";
    private static final String ICON_COLLECTION_MINES = "textures/blocks/stone";
    private static final String ICON_COLLECTION_PICKAXES = "textures/items/diamond_pickaxe";
    private static final String ICON_COLLECTION_ARMOR = "textures/items/iron_chestplate";
    private static final String ICON_COLLECTION_PETS = "textures/items/bone";
    private static final String ICON_AFK = "textures/items/feather";
    private static final String ICON_PLAYTIME = "textures/items/clock_item";
    private static final String ICON_ZENTIUM = "textures/items/amethyst_shard";
    private static final String ICON_FORGE = "textures/items/netherite_ingot";

    private final MiningTycoon plugin;
    private final Lang lang;
    private final BedrockShopService shopService;

    public BedrockFormService(MiningTycoon plugin) {
        this.plugin = plugin;
        this.lang = new Lang(plugin);
        this.shopService = new BedrockShopService(plugin);
    }

    public void reloadShopCatalog() {
        shopService.reload();
    }

    public boolean isBedrock(Player player) {
        try {
            return FloodgateApi.getInstance().isFloodgatePlayer(player.getUniqueId());
        } catch (Throwable ignored) {
            return player.getUniqueId().toString().startsWith("00000000-0000-0000-0009");
        }
    }

    // ---------------------------------------------------------------------
    // Main menu and categories
    // ---------------------------------------------------------------------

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
        add(form, actions, tr(player, "menu.progression"), ICON_PROGRESSION,
                () -> openProgressionMenu(player));
        add(form, actions, "§a§lDaily Contracts", ICON_CONTRACTS,
                () -> openContracts(player));
        add(form, actions, "§d§lPet Levels", ICON_PET_LEVELS,
                () -> openPetLevels(player, 0));
        add(form, actions, "§5§lPickaxe Workshop", ICON_WORKSHOP,
                () -> openPickaxeSpecialization(player));
        add(form, actions, "§f§lZentium Shop", ICON_ZENTIUM,
                () -> openZentiumShop(player));
        add(form, actions, "§4§lRebirth Forge", ICON_FORGE,
                () -> openRebirthForge(player));
        add(form, actions, "§3§lMy Stats", ICON_STATS,
                () -> openMyStats(player));
        add(form, actions, tr(player, "menu.mines"), ICON_MINES,
                () -> openMinesMenu(player));
        add(form, actions, tr(player, "menu.services"), ICON_SERVICES,
                () -> openServicesMenu(player));
        add(form, actions, tr(player, "menu.close"), ICON_CLOSE, null);

        handler(form, actions);
        send(player, form.build());
    }

    private void openProgressionMenu(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<Runnable> actions = new ArrayList<>();

        String content = tr(player, "menu.content",
                String.valueOf(data.getLevel()),
                NumberFormatter.format(data.getExperience()),
                NumberFormatter.format(data.getExperienceNeeded()),
                String.valueOf(data.getPrestige()),
                String.valueOf(data.getRebirthPoints()));

        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "menu.progression"))
                .content(content);
        add(form, actions, tr(player, "menu.stats"), ICON_STATS, () -> openStats(player));
        add(form, actions, tr(player, "menu.prestige"), ICON_PRESTIGE, () -> openPrestige(player));
        add(form, actions, "§a§lDaily Contracts", ICON_CONTRACTS, () -> openContracts(player));
        add(form, actions, "§d§lPet Levels", ICON_PET_LEVELS, () -> openPetLevels(player, 0));
        add(form, actions, "§5§lPickaxe Workshop", ICON_WORKSHOP,
                () -> openPickaxeSpecialization(player));
        add(form, actions, tr(player, "menu.leaderboard"), ICON_LEADERBOARD, () -> openLeaderboard(player));
        add(form, actions, "§9§lMine Mastery", ICON_MASTERY, () -> openMastery(player, 0));
        add(form, actions, tr(player, "collection.title"), ICON_COLLECTION, () -> openCollection(player));
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openMainMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    private void openMinesMenu(Player player) {
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "menu.mines"))
                .content(tr(player, "fasttp.content"));
        add(form, actions, tr(player, "menu.fasttp"), ICON_FASTTP, () -> openFastTravel(player, 0));
        add(form, actions, tr(player, "menu.shop"), ICON_SHOP, () -> openShop(player, 0));
        add(form, actions, tr(player, "menu.pets"), ICON_PETS, () -> openPets(player, 0));
        add(form, actions, tr(player, "menu.armor"), ICON_ARMOR, () -> openArmor(player, 0));
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openMainMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    // ---------------------------------------------------------------------
    // Native Bedrock shop / pets / armor
    // ---------------------------------------------------------------------

    public void openShop(Player player, int requestedPage) {
        openCatalog(player, BedrockShopService.Kind.PICKAXE, requestedPage);
    }

    public void openPets(Player player, int requestedPage) {
        openCatalog(player, BedrockShopService.Kind.PET, requestedPage);
    }

    private void openCatalog(Player player, BedrockShopService.Kind kind, int requestedPage) {
        List<BedrockShopService.Entry> entries = kind == BedrockShopService.Kind.PICKAXE
                ? shopService.pickaxes()
                : shopService.pets();
        String title = kind == BedrockShopService.Kind.PICKAXE ? "§8Pickaxe Shop" : "§8Pet Shop";
        if (entries.isEmpty()) {
            openCatalogUnavailable(player, title, () -> openMinesMenu(player));
            return;
        }

        int perPage = 10;
        int totalPages = Math.max(1, (int) Math.ceil(entries.size() / (double) perPage));
        int page = Math.max(0, Math.min(totalPages - 1, requestedPage));
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title(title)
                .content("§7Balance: §6" + shopService.balance(player)
                        + "\n§7Page §e" + (page + 1) + "§7/§e" + totalPages
                        + "\n\n§7Tap an item to see its details and buy it.");

        int start = page * perPage;
        int end = Math.min(entries.size(), start + perPage);
        for (int index = start; index < end; index++) {
            BedrockShopService.Entry entry = entries.get(index);
            final int returnPage = page;
            String label = shopService.displayName(entry) + " §8| §6"
                    + shopService.formatPrice(entry.price());
            add(form, actions, label, shopService.icon(entry),
                    () -> openPurchaseConfirm(player, entry, () -> openCatalog(player, kind, returnPage)));
        }

        if (page > 0) {
            final int previous = page - 1;
            add(form, actions, "§ePrevious page", ICON_BACK,
                    () -> openCatalog(player, kind, previous));
        }
        if (page < totalPages - 1) {
            final int following = page + 1;
            add(form, actions, "§eNext page", ICON_BACK,
                    () -> openCatalog(player, kind, following));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openMinesMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    public void openArmor(Player player, int requestedPage) {
        List<BedrockShopService.ArmorSet> sets = shopService.armorSets();
        if (sets.isEmpty()) {
            openCatalogUnavailable(player, "§2Armor Shop", () -> openMinesMenu(player));
            return;
        }

        int perPage = 9;
        int totalPages = Math.max(1, (int) Math.ceil(sets.size() / (double) perPage));
        int page = Math.max(0, Math.min(totalPages - 1, requestedPage));
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§2Armor Shop")
                .content("§7Balance: §6" + shopService.balance(player)
                        + "\n§7Page §e" + (page + 1) + "§7/§e" + totalPages
                        + "\n\n§7Choose a set to view its three pieces.");

        int start = page * perPage;
        int end = Math.min(sets.size(), start + perPage);
        for (int index = start; index < end; index++) {
            BedrockShopService.ArmorSet set = sets.get(index);
            final int returnPage = page;
            String label = set.name() + " §8| §6"
                    + shopService.formatPrice(set.totalPrice());
            add(form, actions, label, shopService.armorSetIcon(set),
                    () -> openArmorSet(player, set, returnPage));
        }

        if (page > 0) {
            final int previous = page - 1;
            add(form, actions, "§ePrevious page", ICON_BACK,
                    () -> openArmor(player, previous));
        }
        if (page < totalPages - 1) {
            final int following = page + 1;
            add(form, actions, "§eNext page", ICON_BACK,
                    () -> openArmor(player, following));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openMinesMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private void openArmorSet(Player player, BedrockShopService.ArmorSet set, int returnPage) {
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§2" + set.name())
                .content("§7Balance: §6" + shopService.balance(player)
                        + "\n\n§7Choose a piece to buy.");

        for (BedrockShopService.Entry piece : set.pieces()) {
            String label = "§7" + shopService.armorPieceLabel(piece) + " §8| §6"
                    + shopService.formatPrice(piece.price());
            add(form, actions, label, shopService.icon(piece),
                    () -> openPurchaseConfirm(player, piece,
                            () -> openArmorSet(player, set, returnPage)));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK,
                () -> openArmor(player, returnPage));
        handler(form, actions);
        send(player, form.build());
    }

    private void openPurchaseConfirm(Player player, BedrockShopService.Entry entry,
                                     Runnable returnAction) {
        StringBuilder content = new StringBuilder();
        content.append("§7Item: §f").append(shopService.displayName(entry)).append("\n");
        content.append("§7Price: §6").append(shopService.formatPrice(entry.price())).append("\n");
        content.append("§7Balance: §6").append(shopService.balance(player)).append("\n");
        if (entry.previousId() != null) {
            boolean owned = shopService.hasPickaxe(player, entry.previousId());
            content.append("§7Requires: ").append(shopService.previousName(entry.previousId()))
                    .append(owned ? " §a(owned)" : " §c(missing)").append("\n");
        }
        content.append("\n");
        List<String> lore = shopService.lore(entry);
        int limit = Math.min(8, lore.size());
        for (int i = 0; i < limit; i++) {
            content.append(lore.get(i)).append("\n");
        }

        ModalForm form = ModalForm.builder()
                .title("§8Confirm purchase")
                .content(content.toString())
                .button1("§aBuy")
                .button2("§cCancel")
                .validResultHandler(response -> {
                    if (response.clickedFirst()) {
                        BedrockShopService.PurchaseResult result =
                                shopService.purchase(player, entry);
                        player.sendMessage(purchaseMessage(result, entry));
                    }
                    next(returnAction);
                })
                .closedOrInvalidResultHandler(() -> next(returnAction))
                .build();
        send(player, form);
    }

    private String purchaseMessage(BedrockShopService.PurchaseResult result,
                                   BedrockShopService.Entry entry) {
        return switch (result) {
            case SUCCESS -> "§aPurchased §f" + shopService.displayName(entry)
                    + "§a for §6" + shopService.formatPrice(entry.price()) + "§a.";
            case NO_MONEY -> "§cYou need §6" + shopService.formatPrice(entry.price()) + "§c.";
            case NO_PREVIOUS -> "§cYou need the previous pickaxe first.";
            case UNAVAILABLE -> "§cThis item is currently unavailable.";
        };
    }

    private void openCatalogUnavailable(Player player, String title, Runnable backAction) {
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title(title)
                .content("§cShop data is unavailable.\n\n"
                        + "§7Ask an admin to check the DeluxeMenus shop files.");
        add(form, actions, "§7Back", ICON_BACK, backAction);
        handler(form, actions);
        send(player, form.build());
    }

    private void openServicesMenu(Player player) {
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "menu.services"))
                .content(tr(player, "help.content"));
        add(form, actions, tr(player, "menu.settings"), ICON_SETTINGS, () -> openSettings(player));
        add(form, actions, tr(player, "menu.help"), ICON_HELP, () -> openHelp(player));
        add(form, actions, tr(player, "menu.lobby"), ICON_LOBBY, () -> runCommand(player, "lobby"));
        add(form, actions, tr(player, "menu.visibility"), ICON_VISIBILITY,
                () -> runCommand(player, "playerhide"));
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openMainMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    // ---------------------------------------------------------------------
    // Progression
    // ---------------------------------------------------------------------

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
        add(form, actions, tr(player, "menu.prestige"), ICON_PRESTIGE, () -> openPrestige(player));
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    public void openPickaxeSpecialization(Player player) {
        PickaxeSpecializationManager manager = plugin.getPickaxeSpecializationManager();
        int heldSlot = manager.getHeldPickaxeSlot(player);
        if (heldSlot >= 0) {
            openPickaxeSpecialization(player, heldSlot);
            return;
        }
        List<Integer> slots = manager.getPickaxeSlots(player);
        if (slots.isEmpty()) {
            player.sendMessage("§cYou have no MiningTycoon pickaxe in your inventory.");
            return;
        }
        if (slots.size() == 1) {
            openPickaxeSpecialization(player, slots.get(0));
            return;
        }
        openPickaxeSelector(player, 0);
    }

    private void openPickaxeSelector(Player player, int requestedPage) {
        PickaxeSpecializationManager manager = plugin.getPickaxeSpecializationManager();
        List<Integer> slots = manager.getPickaxeSlots(player);
        if (slots.isEmpty()) {
            player.sendMessage("§cYou have no MiningTycoon pickaxe in your inventory.");
            return;
        }
        int perPage = 8;
        int pages = Math.max(1, (int) Math.ceil(slots.size() / (double) perPage));
        int page = Math.max(0, Math.min(pages - 1, requestedPage));
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§d§lSelect Pickaxe §7(" + (page + 1) + "/" + pages + ")")
                .content("§7Choose the pickaxe you want to customize."
                        + "\n§7Only pickaxes in your inventory are listed.");

        int start = page * perPage;
        int end = Math.min(slots.size(), start + perPage);
        for (int index = start; index < end; index++) {
            int slot = slots.get(index);
            ItemStack item = manager.getPickaxeAt(player, slot);
            if (item == null) {
                continue;
            }
            String pickaxeId = plugin.getItemManager().getPickaxeId(item);
            String name = plugin.getCollectionLogManager().prettyItemName(item);
            PickaxeSpecializationManager.Type type = manager.getType(item);
            String path = type == PickaxeSpecializationManager.Type.NONE
                    ? "§8None"
                    : (type == PickaxeSpecializationManager.Type.FORTUNE ? "§6" : "§b")
                    + type.label();
            String label = "§d" + name + " §8| §7Path: " + path;
            final int selectedSlot = slot;
            add(form, actions, label, materialIcon(item),
                    () -> openPickaxeSpecialization(player, selectedSlot));
        }

        if (page > 0) {
            final int previous = page - 1;
            add(form, actions, "§a« Previous page", ICON_BACK,
                    () -> openPickaxeSelector(player, previous));
        }
        if (page < pages - 1) {
            final int following = page + 1;
            add(form, actions, "§aNext page »", ICON_BACK,
                    () -> openPickaxeSelector(player, following));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    public void openPickaxeSpecialization(Player player, int slot) {
        PickaxeSpecializationManager manager = plugin.getPickaxeSpecializationManager();
        ItemStack tool = manager.getPickaxeAt(player, slot);
        if (tool == null) {
            openPickaxeSpecialization(player);
            return;
        }
        String pickaxeId = plugin.getItemManager().getPickaxeId(tool);
        PickaxeSpecializationManager.Type current = manager.getType(tool);
        String toolName = plugin.getCollectionLogManager().prettyItemName(tool);
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§d§lPickaxe Workshop")
                .content("§7Held: §f" + toolName
                        + "\n§7Current: " + (current == PickaxeSpecializationManager.Type.NONE
                        ? "§8None" : "§d" + current.label())
                        + "\n" + enchantSummary(tool, pickaxeId)
                        + "\n\n§7Path bonuses add to your current enchants."
                        + "\n§7The choice is stored on the pickaxe.");

        String fortunePrefix = current == PickaxeSpecializationManager.Type.FORTUNE ? "§a✓ " : "§6";
        add(form, actions, fortunePrefix + "§lFortune §8| §7+"
                        + NumberFormatter.format(manager.getFortuneExpPercent()) + "% EXP, +"
                        + NumberFormatter.format(manager.getFortuneCoinPercent()) + "% coins, +"
                        + manager.getFortuneLuckyTierBonus() + " Lucky tier",
                "textures/items/gold_ingot", () -> {
                    ItemStack selected = manager.getPickaxeAt(player, slot);
                    if (selected == null) {
                        player.sendMessage("§cThat pickaxe is no longer in your inventory.");
                        openPickaxeSpecialization(player);
                        return;
                    }
                    manager.setType(selected, PickaxeSpecializationManager.Type.FORTUNE);
                    player.getInventory().setItem(slot, selected);
                    player.sendMessage("§d§lPICKAXE WORKSHOP §8» §fYour pickaxe is now §dFortune§f.");
                    openPickaxeSpecialization(player, slot);
                });

        String velocityPrefix = current == PickaxeSpecializationManager.Type.VELOCITY ? "§a✓ " : "§b";
        boolean hasHaste = manager.hasHasteEnchant(tool);
        String velocityHaste = hasHaste
                ? "§7Haste procs: +" + manager.getVelocityHasteProcBonus() + " level, +"
                + NumberFormatter.format((manager.getVelocityHasteDurationMultiplier() - 1.0) * 100.0)
                + "% duration"
                : "§7Haste " + manager.getVelocityHasteName() + " while held";
        add(form, actions, velocityPrefix + "§lVelocity §8| " + velocityHaste
                        + ", +" + NumberFormatter.format(manager.getVelocityVeinChance())
                        + "% Vein if enchanted",
                "textures/items/feather", () -> {
                    ItemStack selected = manager.getPickaxeAt(player, slot);
                    if (selected == null) {
                        player.sendMessage("§cThat pickaxe is no longer in your inventory.");
                        openPickaxeSpecialization(player);
                        return;
                    }
                    manager.setType(selected, PickaxeSpecializationManager.Type.VELOCITY);
                    player.getInventory().setItem(slot, selected);
                    player.sendMessage("§d§lPICKAXE WORKSHOP §8» §fYour pickaxe is now §dVelocity§f.");
                    openPickaxeSpecialization(player, slot);
                });

        if (manager.getPickaxeSlots(player).size() > 1) {
            add(form, actions, "§eChange pickaxe", "textures/items/diamond_pickaxe",
                    () -> openPickaxeSelector(player, 0));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private String enchantSummary(ItemStack tool, String pickaxeId) {
        int haste = plugin.getItemManager().getPickaxeHasteLevel(pickaxeId);
        int lucky = plugin.getItemManager().getPickaxeLuckyMinerLevel(pickaxeId);
        int efficiency = plugin.getItemManager().getPickaxesConfig()
                .getInt(pickaxeId + ".efficiency", 0);
        int vein = plugin.getItemManager().getPickaxeVeinMinerLevel(pickaxeId);
        if (vein <= 0) {
            vein = plugin.getItemManager().getPickaxeVeinMinerLevelFromItem(tool);
        }
        return "§7Haste: §e" + (haste > 0 ? haste : "None")
                + " §8| §7Lucky: §e" + lucky
                + "\n§7Efficiency: §e" + efficiency
                + " §8| §7VeinMiner: §e" + (vein > 0 ? vein : "None");
    }

    public void openPetLevels(Player player, int requestedPage) {
        List<ItemStack> pets = plugin.getPetLevelManager().getOwnedPetItems(player);
        int perPage = 8;
        int pages = Math.max(1, (int) Math.ceil(pets.size() / (double) perPage));
        int page = Math.max(0, Math.min(pages - 1, requestedPage));

        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§d§lPet Levels §7(" + (page + 1) + "/" + pages + ")")
                .content("§7" + activePetLine(player)
                        + "\n§7Mine ore blocks with a pet equipped"
                        + "\n§7to earn pet EXP and evolve it."
                        + (pets.isEmpty()
                        ? "\n\n§7No pets found. Buy or trade a pet to start."
                        : "\n§7Click a pet to view its progress."));

        int start = page * perPage;
        int end = Math.min(pets.size(), start + perPage);
        for (int index = start; index < end; index++) {
            ItemStack pet = pets.get(index);
            String petId = plugin.getItemManager().getPetId(pet);
            if (petId == null) {
                continue;
            }
            String name = plugin.getPetLevelManager().getPetName(petId);
            int level = plugin.getPetLevelManager().getLevel(pet);
            String stage = plugin.getPetLevelManager().getStageName(
                    plugin.getPetLevelManager().getStage(level));
            String label = "§d" + name + " §7Lv §e" + level + " §8| §d" + stage;
            final ItemStack selectedPet = pet.clone();
            final int currentPage = page;
            add(form, actions, label, ICON_PETS,
                    () -> openPetDetail(player, selectedPet, currentPage));
        }

        if (page > 0) {
            final int previous = page - 1;
            add(form, actions, "§a« Previous page", ICON_BACK,
                    () -> openPetLevels(player, previous));
        }
        if (page < pages - 1) {
            final int following = page + 1;
            add(form, actions, "§aNext page »", ICON_BACK,
                    () -> openPetLevels(player, following));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private void openPetDetail(Player player, ItemStack petItem, int page) {
        String petId = plugin.getItemManager().getPetId(petItem);
        if (petId == null) {
            openPetLevels(player, page);
            return;
        }
        int level = plugin.getPetLevelManager().getLevel(petItem);
        int needed = plugin.getPetLevelManager().getExperienceNeeded(level);
        int stage = plugin.getPetLevelManager().getStage(level);
        String content = "§7Level: §e" + level + "§7/§e" + plugin.getPetLevelManager().getMaxLevel()
                + "\n§7Stage: §d" + plugin.getPetLevelManager().getStageName(stage)
                + "\n§7EXP: " + (needed > 0
                ? "§e" + NumberFormatter.format(plugin.getPetLevelManager().getExperience(petItem))
                + "§7/§e" + NumberFormatter.format(needed)
                : "§aMAX LEVEL")
                + "\n§7EXP bonus: §3+" + NumberFormatter.format(
                plugin.getPetLevelManager().getExpBonus(petItem)) + "✦"
                + "\n§7Coin bonus: §6+" + NumberFormatter.format(
                plugin.getPetLevelManager().getMoneyBonus(petItem)) + "⛁"
                + "\n\n§7Mine ore blocks with this pet equipped"
                + "\n§7to earn pet EXP and evolve it.";
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§d§l" + plugin.getPetLevelManager().getPetName(petId))
                .content(content);
        add(form, actions, "§7« Pet Levels", ICON_BACK,
                () -> openPetLevels(player, page));
        handler(form, actions);
        send(player, form.build());
    }

    private String activePetLine(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        String petId = helmet == null ? null : plugin.getItemManager().getPetId(helmet);
        if (petId == null) {
            return "Active pet: none";
        }
        int level = plugin.getPetLevelManager().getLevel(helmet);
        return "Active pet: " + plugin.getPetLevelManager().getPetName(petId)
                + " Lv " + level + ", "
                + plugin.getPetLevelManager().getStageName(
                plugin.getPetLevelManager().getStage(level));
    }

    public void openMyStats(Player player) {
        PlayerStatsService stats = plugin.getPlayerStatsService();
        String content = section("Progression", stats.progression(player))
                + "\n\n" + section("Economy", stats.economy(player))
                + "\n\n" + section("Pickaxe", stats.pickaxe(player))
                + "\n\n" + section("Armor Set", stats.armor(player))
                + "\n\n" + section("Rebirth Forge", stats.rebirth(player))
                + "\n\n" + section("Zentium Upgrades", stats.zentium(player))
                + "\n\n" + section("Pet", stats.pet(player))
                + "\n\n" + section("Mastery & Collection", stats.misc(player));
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§3§lMy Stats")
                .content(content);
        add(form, actions, "§aRefresh", ICON_STATS, () -> openMyStats(player));
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openMainMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private String section(String title, List<String> lines) {
        return "§e§l" + title + "\n§r" + String.join("\n", lines);
    }

    public void openRebirthForge(Player player) {
        RebirthForgeManager manager = plugin.getRebirthForgeManager();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int cores = manager.getCores(data);
        double active = cores * RebirthForgeManager.CORE_BONUS * 100;
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§4§lRebirth Forge")
                .content("§7Fragments: §5" + manager.countFragments(player)
                        + "\n§7Rebirth Cores: §5" + cores
                        + "§7/§5" + RebirthForgeManager.MAX_CORES
                        + (cores > 0
                        ? "\n§aActive: §e+" + NumberFormatter.format(active)
                        + "% EXP §7and §6+" + NumberFormatter.format(active) + "% coins"
                        : "\n§7No active Rebirth Core bonus yet.")
                        + "\n§7Balance: §6" + NumberFormatter.format(
                        plugin.getEconomyManager().getBalance(player))
                        + "\n\n§7Ascendant Pickaxe: 1 Omniscient, "
                        + RebirthForgeManager.PICKAXE_FRAGMENTS + " fragments, "
                        + manager.formatCoins(RebirthForgeManager.PICKAXE_COINS) + " coins"
                        + "\n§7Rebirth Core: " + RebirthForgeManager.CORE_FRAGMENTS
                        + " fragments, " + manager.formatCoins(RebirthForgeManager.CORE_COINS)
                        + " coins");

        add(form, actions, "§d§lAscendant Pickaxe §8| §7"
                        + RebirthForgeManager.PICKAXE_FRAGMENTS + " fragments",
                "textures/items/netherite_pickaxe", () -> {
                    RebirthForgeManager.Result result = manager.craftPickaxe(player);
                    sendForgeResult(player, result, "Ascendant Pickaxe");
                    openRebirthForge(player);
                });

        add(form, actions, "§5§lRebirth Core §7R" + cores
                        + "/" + RebirthForgeManager.MAX_CORES
                        + " §8| §7" + RebirthForgeManager.CORE_FRAGMENTS + " fragments",
                "textures/items/nether_star", () -> {
                    RebirthForgeManager.Result result = manager.craftCore(player);
                    if (result == RebirthForgeManager.Result.SUCCESS) {
                        PlayerData fresh = plugin.getPlayerDataManager().getPlayerData(player);
                        int total = manager.getCores(fresh);
                        double bonus = total * RebirthForgeManager.CORE_BONUS * 100;
                        player.sendMessage("§4§lREBIRTH FORGE §8» §aCrafted Rebirth Core §e"
                                + total + "§7/§5" + RebirthForgeManager.MAX_CORES
                                + "§a. Active: §e+" + NumberFormatter.format(bonus)
                                + "% EXP §7and §6+" + NumberFormatter.format(bonus)
                                + "% coins§a.");
                    } else {
                        sendForgeResult(player, result, "Rebirth Core");
                    }
                    openRebirthForge(player);
                });

        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openMainMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private void sendForgeResult(Player player, RebirthForgeManager.Result result, String name) {
        switch (result) {
            case SUCCESS -> player.sendMessage(
                    "§4§lREBIRTH FORGE §8» §aCrafted §f" + name + "§a.");
            case MAXED -> player.sendMessage(
                    "§4§lREBIRTH FORGE §8» §7This upgrade is already maxed.");
            case NO_FRAGMENTS -> player.sendMessage(
                    "§4§lREBIRTH FORGE §8» §7You need more Rebirth Fragments.");
            case NO_PICKAXE -> player.sendMessage(
                    "§4§lREBIRTH FORGE §8» §7You need an Omniscient Pickaxe.");
            case NO_COINS -> player.sendMessage(
                    "§4§lREBIRTH FORGE §8» §7You need more coins.");
            case UNAVAILABLE -> player.sendMessage(
                    "§4§lREBIRTH FORGE §8» §7Crafting is unavailable.");
        }
    }

    public void openZentiumShop(Player player) {
        ZentiumShopManager manager = plugin.getZentiumShopManager();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§f§lZentium Shop")
                .content("§7Balance: §d" + NumberFormatter.format(manager.getBalance(player))
                        + " Zentium"
                        + "\n§7Total earned: §d" + manager.getTotalEarned(data)
                        + "\n\n§7Fortune: Coins, Wisdom: EXP"
                        + "\n§7Lucky: drops, Vein: VeinMiner"
                        + "\n§7Costs are in Zentium.");

        for (ZentiumShopManager.Upgrade upgrade : ZentiumShopManager.Upgrade.values()) {
            int rank = manager.getRank(data, upgrade);
            int maxRank = upgrade.maxRank();
            String shortName = upgrade.label().replace(" Core", "");
            if (rank >= maxRank) {
                add(form, actions, upgrade.color() + "§l" + shortName
                                + " §8| §aMaxed",
                        materialIcon(upgrade.icon()), null);
                continue;
            }
            int cost = manager.getCost(data, upgrade);
            add(form, actions, upgrade.color() + "§l" + shortName
                            + " §7R" + rank + "/" + maxRank
                            + " §8| §d" + cost,
                    materialIcon(upgrade.icon()), () -> {
                        ZentiumShopManager.Result result = manager.buy(player, upgrade);
                        switch (result) {
                            case SUCCESS -> player.sendMessage(
                                    "§d§lZENTIUM SHOP §8» §aUpgrade purchased: §f"
                                            + upgrade.label() + "§a.");
                            case MAXED -> player.sendMessage(
                                    "§d§lZENTIUM SHOP §8» §7This upgrade is already maxed.");
                            case NOT_ENOUGH -> player.sendMessage(
                                    "§d§lZENTIUM SHOP §8» §7You do not have enough Zentium.");
                            case UNAVAILABLE -> player.sendMessage(
                                    "§d§lZENTIUM SHOP §8» §7The Zentium economy is unavailable.");
                        }
                        openZentiumShop(player);
                    });
        }

        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openMainMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    public void openContracts(Player player) {
        if (!plugin.getDailyContractManager().isEnabled()) {
            player.sendMessage("§cDaily contracts are currently disabled.");
            return;
        }
        plugin.getDailyContractManager().ensureDaily(player);
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<PlayerData.ContractState> contracts = data.getDailyContracts();
        int claimed = plugin.getDailyContractManager().claimedCount(data);
        boolean allClaimed = plugin.getDailyContractManager().allClaimed(data);
        boolean bonusClaimed = data.isContractBonusClaimed();
        String bonusLine = bonusClaimed ? "§7Daily bonus: §aClaimed"
                : allClaimed ? "§7Daily bonus: §eReady to claim"
                : "§7Daily bonus: §7complete all 3 contracts";
        String specialistLine = "";
        for (PlayerData.ContractState contract : contracts) {
            if (DailyContractManager.Type.fromKey(contract.getType())
                    == DailyContractManager.Type.MINE_ZONE) {
                specialistLine = "\n§7Specialist mine: §b"
                        + plugin.getCollectionLogManager().getMineName(contract.getZone());
                break;
            }
        }
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§b§lDaily Contracts")
                .content("§7Date: §e" + data.getContractDate()
                        + "\n§7Resets in: §e" + formatReset(plugin.getDailyContractManager().secondsUntilReset())
                        + "\n§7Claimed: §e" + claimed + "§7/§e" + DailyContractManager.CONTRACT_COUNT
                        + specialistLine
                        + "\n" + bonusLine
                        + "\n§7Rewards include EXP and coins.");

        for (int index = 0; index < contracts.size(); index++) {
            PlayerData.ContractState contract = contracts.get(index);
            DailyContractManager.Type type = DailyContractManager.Type.fromKey(contract.getType());
            boolean ready = !contract.isClaimed() && contract.getProgress() >= contract.getTarget();
            String state = contract.isClaimed() ? "§a✓ " : ready ? "§e! " : "§b";
            String label = state + type.label()
                    + " §8[§e" + NumberFormatter.format(contract.getProgress())
                    + "§7/§e" + NumberFormatter.format(contract.getTarget()) + "§8] §e"
                    + NumberFormatter.format(contract.getRewardExp()) + " EXP";
            Runnable action;
            if (ready) {
                final int contractIndex = index;
                action = () -> {
                    if (plugin.getDailyContractManager().claim(player, contractIndex)) {
                        openContracts(player);
                    }
                };
            } else if (contract.isClaimed()) {
                action = null;
            } else {
                action = () -> {
                    player.sendMessage("§7This contract is not complete yet.");
                    openContracts(player);
                };
            }
            add(form, actions, label, contractIcon(contract), action);
        }

        if (allClaimed && !bonusClaimed) {
            add(form, actions, "§d§lClaim Daily Bonus §8(§e"
                            + NumberFormatter.format(plugin.getDailyContractManager().bonusExp(data))
                            + " EXP§8, §6"
                            + NumberFormatter.format(plugin.getDailyContractManager().bonusCoins(data))
                            + " coins§8)",
                    "textures/items/nether_star", () -> {
                        if (plugin.getDailyContractManager().claimBonus(player)) {
                            openContracts(player);
                        }
                    });
        }

        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private String contractIcon(PlayerData.ContractState contract) {
        return switch (DailyContractManager.Type.fromKey(contract.getType())) {
            case ORE_RUSH -> ICON_MINES;
            case MINE_ZONE -> blockIcon(contract.getZone());
            case MINE_TOUR -> ICON_LOBBY;
        };
    }

    private String formatReset(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        return Math.max(1, minutes) + "m";
    }

    public void openMastery(Player player, int requestedPage) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        int perPage = 8;
        int pages = Math.max(1, (int) Math.ceil(40 / (double) perPage));
        int page = Math.max(0, Math.min(pages - 1, requestedPage));
        int stars = plugin.getMineMasteryManager().getStars(data);
        int maxStars = plugin.getMineMasteryManager().getMaxStars();
        double bonus = (plugin.getMineMasteryManager().getGlobalMultiplier(data) - 1) * 100;
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§b§lMine Mastery §7(" + (page + 1) + "/" + pages + ")")
                .content("§7Stars: §e" + stars + "§7/§e" + maxStars
                        + "\n§7Global bonus: §a+" + String.format("%.1f", bonus) + "%"
                        + "\n§7Mine every mine to earn stars.");
        int start = page * perPage + 1;
        int end = Math.min(40, start + perPage - 1);
        for (int zone = start; zone <= end; zone++) {
            int blocks = data.getMineBlocks(zone);
            int tier = plugin.getMineMasteryManager().getTier(data, zone);
            int maxTier = plugin.getMineMasteryManager().getMaxTier();
            String name = plugin.getCollectionLogManager().getMineName(zone);
            form.button("§b" + name + " §7T" + tier + "/" + maxTier + " §8(" + blocks + " blocks)",
                    FormImage.Type.PATH, blockIcon(zone));
            actions.add(null);
        }
        if (page > 0) {
            final int previous = page - 1;
            add(form, actions, "§a« Previous page", ICON_BACK, () -> openMastery(player, previous));
        }
        if (page < pages - 1) {
            final int following = page + 1;
            add(form, actions, "§aNext page »", ICON_BACK, () -> openMastery(player, following));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    public void openCollection(Player player) {
        plugin.getCollectionLogManager().scanInventory(player);
        CollectionLogManager.Progress progress = plugin.getCollectionLogManager().getProgress(player);
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "collection.title"))
                .content(tr(player, "collection.content", progress.summary()));
        add(form, actions, tr(player, "collection.mines"), ICON_COLLECTION_MINES,
                () -> openCollectionCategory(player, "mines", 0));
        add(form, actions, tr(player, "collection.pickaxes"), ICON_COLLECTION_PICKAXES,
                () -> openCollectionCategory(player, "pickaxes", 0));
        add(form, actions, tr(player, "collection.armor"), ICON_COLLECTION_ARMOR,
                () -> openCollectionCategory(player, "armor", 0));
        add(form, actions, tr(player, "collection.pets"), ICON_COLLECTION_PETS,
                () -> openCollectionCategory(player, "pets", 0));
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private void openCollectionCategory(Player player, String type, int requestedPage) {
        CollectionLogManager manager = plugin.getCollectionLogManager();
        int total = collectionSize(type);
        int perPage = 8;
        int pages = Math.max(1, (int) Math.ceil(total / (double) perPage));
        int page = Math.max(0, Math.min(pages - 1, requestedPage));
        List<Runnable> actions = new ArrayList<>();
        String categoryName = switch (type) {
            case "mines" -> tr(player, "collection.mines");
            case "pickaxes" -> tr(player, "collection.pickaxes");
            case "armor" -> tr(player, "collection.armor");
            default -> tr(player, "collection.pets");
        };
        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "collection.page", categoryName,
                        String.valueOf(page + 1), String.valueOf(pages)))
                .content(tr(player, "collection.content", manager.getProgress(player).summary()));

        int start = page * perPage;
        int end = Math.min(total, start + perPage);
        for (int index = start; index < end; index++) {
            CollectionEntry entry = collectionEntry(player, type, index);
            form.button(entry.label(), FormImage.Type.PATH, entry.icon());
            actions.add(null);
        }
        if (page > 0) {
            final int previous = page - 1;
            add(form, actions, tr(player, "fasttp.previous"), ICON_BACK,
                    () -> openCollectionCategory(player, type, previous));
        }
        if (page < pages - 1) {
            final int following = page + 1;
            add(form, actions, tr(player, "fasttp.next"), ICON_BACK,
                    () -> openCollectionCategory(player, type, following));
        }
        add(form, actions, tr(player, "collection.back"), ICON_BACK, () -> openCollection(player));
        handler(form, actions);
        send(player, form.build());
    }

    private int collectionSize(String type) {
        return switch (type) {
            case "mines" -> 40;
            case "pickaxes" -> plugin.getItemManager().getAllPickaxeIds().size();
            case "armor" -> plugin.getCollectionLogManager().getArmorSets().size();
            default -> plugin.getItemManager().getAllPetIds().size();
        };
    }

    private CollectionEntry collectionEntry(Player player, String type, int index) {
        CollectionLogManager manager = plugin.getCollectionLogManager();
        var data = plugin.getPlayerDataManager().getPlayerData(player);
        if (type.equals("mines")) {
            int zone = index + 1;
            boolean found = manager.isMineDiscovered(data, zone);
            String name = manager.getMineName(zone);
            String label = (found ? tr(player, "collection.found") : tr(player, "collection.missing"))
                    + " §r" + name;
            return new CollectionEntry(label, blockIcon(zone));
        }
        if (type.equals("pickaxes")) {
            java.util.List<String> ids = new java.util.ArrayList<>(plugin.getItemManager().getAllPickaxeIds());
            String id = ids.get(index);
            boolean found = manager.isPickaxeDiscovered(data, id);
            String name = manager.prettyItemName(plugin.getItemManager().getPickaxe(id));
            String label = (found ? tr(player, "collection.found") : tr(player, "collection.missing"))
                    + " §r" + name;
            return new CollectionEntry(label, materialIcon(plugin.getItemManager().getPickaxe(id)));
        }
        if (type.equals("armor")) {
            CollectionLogManager.ArmorSet set = manager.getArmorSets().get(index);
            int owned = set.owned(data);
            boolean complete = set.isComplete(data);
            String label = (complete ? tr(player, "collection.found") : tr(player, "collection.missing"))
                    + " §r" + set.name() + " §7(" + owned + "/" + set.pieces().size()
                    + ", RGB " + set.color() + ")";
            var icon = set.pieces().isEmpty() ? null : plugin.getItemManager().getArmor(set.pieces().get(0));
            return new CollectionEntry(label, materialIcon(icon));
        }
        java.util.List<String> ids = new java.util.ArrayList<>(plugin.getItemManager().getAllPetIds());
        String id = ids.get(index);
        boolean found = manager.isPetDiscovered(data, id);
        String name = manager.prettyItemName(plugin.getItemManager().getPet(id));
        String label = (found ? tr(player, "collection.found") : tr(player, "collection.missing"))
                + " §r" + name;
        return new CollectionEntry(label, "textures/items/bone");
    }

    private String materialIcon(org.bukkit.inventory.ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return "textures/items/paper";
        }
        return materialIcon(item.getType());
    }

    private String materialIcon(Material material) {
        return switch (material) {
            case WOODEN_PICKAXE -> "textures/items/wood_pickaxe";
            case WOODEN_SWORD -> "textures/items/wood_sword";
            case WOODEN_AXE -> "textures/items/wood_axe";
            case WOODEN_SHOVEL -> "textures/items/wood_shovel";
            case WOODEN_HOE -> "textures/items/wood_hoe";
            case GOLDEN_PICKAXE -> "textures/items/gold_pickaxe";
            case GOLDEN_SWORD -> "textures/items/gold_sword";
            case GOLDEN_AXE -> "textures/items/gold_axe";
            case GOLDEN_SHOVEL -> "textures/items/gold_shovel";
            case GOLDEN_HOE -> "textures/items/gold_hoe";
            case CLOCK -> "textures/items/clock_item";
            case COMPASS -> "textures/items/compass_item";
            case RECOVERY_COMPASS -> "textures/items/recovery_compass_item";
            default -> {
                String name = material.name().toLowerCase(Locale.ROOT);
                yield "textures/" + (material.isBlock() ? "blocks" : "items") + "/" + name;
            }
        };
    }

    private record CollectionEntry(String label, String icon) {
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
            add(form, actions, tr(player, "prestige.confirm"), ICON_PRESTIGE,
                    () -> openPrestigeConfirm(player, portalType));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));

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

    private String leaderboardColor(LeaderboardService.Type type) {
        return switch (type) {
            case LEVEL -> "§e";
            case PRESTIGE -> "§c";
            case REBIRTH -> "§5";
            case AFK -> "§b";
            case PLAYTIME -> "§a";
            case MONEY_EARNED -> "§6";
            case BALANCE -> "§2";
            case ZENTIUM -> "§d";
        };
    }

    private String leaderboardIcon(LeaderboardService.Type type) {
        return switch (type) {
            case AFK -> ICON_AFK;
            case PLAYTIME -> ICON_PLAYTIME;
            default -> materialIcon(new org.bukkit.inventory.ItemStack(type.icon()));
        };
    }

    public void openLeaderboard(Player player) {
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title("§f§lLeaderboards")
                .content("§7Choose a leaderboard. All categories show the top 10.");
        for (LeaderboardService.Type type : LeaderboardService.Type.values()) {
            add(form, actions, leaderboardColor(type) + "§l" + type.label(),
                    leaderboardIcon(type), () -> openLeaderboardType(player, type, 0));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private void openLeaderboardType(Player player, LeaderboardService.Type type, int requestedPage) {
        List<LeaderboardService.Entry> entries = plugin.getLeaderboardService().top(type, 50);
        int perPage = 10;
        int pages = Math.max(1, (int) Math.ceil(entries.size() / (double) perPage));
        int page = Math.max(0, Math.min(pages - 1, requestedPage));
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title(leaderboardColor(type) + "§l" + type.label()
                        + " §7(" + (page + 1) + "/" + pages + ")")
                .content("§7Top " + Math.min(50, entries.size()) + " players, page §e" + (page + 1)
                        + "§7 of §e" + pages + "§7.\n§7Your rank: §e"
                        + rankLabel(type, player.getUniqueId()));

        int start = page * perPage;
        int end = Math.min(entries.size(), start + perPage);
        for (int index = start; index < end; index++) {
            LeaderboardService.Entry entry = entries.get(index);
            String label = "§e#" + (index + 1) + " §f" + entry.name() + " §8, §7" + entry.value();
            form.button(label, FormImage.Type.URL,
                    "https://mc-heads.net/avatar/" + entry.uuid() + "/64");
            actions.add(null);
        }
        if (page > 0) {
            final int previous = page - 1;
            add(form, actions, "§a« Previous page", ICON_BACK,
                    () -> openLeaderboardType(player, type, previous));
        }
        if (page < pages - 1) {
            final int following = page + 1;
            add(form, actions, "§aNext page »", ICON_BACK,
                    () -> openLeaderboardType(player, type, following));
        }
        add(form, actions, "§7« Leaderboards", ICON_BACK, () -> openLeaderboard(player));
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openProgressionMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    private String rankLabel(LeaderboardService.Type type, java.util.UUID uuid) {
        int rank = plugin.getLeaderboardService().rank(type, uuid);
        return rank > 0 ? "#" + rank : "Unranked";
    }

    // ---------------------------------------------------------------------
    // Mines / fast travel
    // ---------------------------------------------------------------------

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
            String icon = blockIcon(zone);

            String label = locked
                    ? tr(player, "fasttp.locked_zone", zoneName, String.valueOf(requirement))
                    : tr(player, "fasttp.zone", zoneName, String.valueOf(requirement));
            add(form, actions, label, icon, locked ? null : () -> {
                player.closeInventory();
                player.performCommand("fasttp zone " + zoneNumber);
            });
        }

        if (page > 0) {
            final int previous = page - 1;
            add(form, actions, tr(player, "fasttp.previous"), ICON_BACK,
                    () -> openFastTravel(player, previous));
        }
        if (page < totalPages - 1) {
            final int following = page + 1;
            add(form, actions, tr(player, "fasttp.next"), ICON_BACK,
                    () -> openFastTravel(player, following));
        }
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openMinesMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    // ---------------------------------------------------------------------
    // Settings / help
    // ---------------------------------------------------------------------

    public void openSettings(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        List<Runnable> actions = new ArrayList<>();
        String content = tr(player, "settings.content",
                tr(player, data.isDropMessagesEnabled() ? "settings.enabled" : "settings.disabled"),
                tr(player, data.isLevelUpSoundEnabled() ? "settings.enabled" : "settings.disabled"));

        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "settings.title"))
                .content(content);
        add(form, actions, tr(player, "settings.toggle_drops") + " §8["
                        + tr(player, data.isDropMessagesEnabled() ? "settings.enabled" : "settings.disabled") + "§8]",
                data.isDropMessagesEnabled() ? ICON_TOGGLE_ON : ICON_TOGGLE_OFF,
                () -> {
                    data.setDropMessagesEnabled(!data.isDropMessagesEnabled());
                    openSettings(player);
                });
        add(form, actions, tr(player, "settings.toggle_sound") + " §8["
                        + tr(player, data.isLevelUpSoundEnabled() ? "settings.enabled" : "settings.disabled") + "§8]",
                data.isLevelUpSoundEnabled() ? ICON_TOGGLE_ON : ICON_TOGGLE_OFF,
                () -> {
                    data.setLevelUpSoundEnabled(!data.isLevelUpSoundEnabled());
                    openSettings(player);
                });
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openServicesMenu(player));

        handler(form, actions);
        send(player, form.build());
    }

    public void openHelp(Player player) {
        List<Runnable> actions = new ArrayList<>();
        SimpleForm.Builder form = SimpleForm.builder()
                .title(tr(player, "help.title"))
                .content(tr(player, "help.content"));
        add(form, actions, tr(player, "menu.back"), ICON_BACK, () -> openServicesMenu(player));
        handler(form, actions);
        send(player, form.build());
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private void add(SimpleForm.Builder form, List<Runnable> actions, String label, String icon, Runnable action) {
        if (icon != null) {
            form.button(label, FormImage.Type.PATH, icon);
        } else {
            form.button(label);
        }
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
        // Geyser needs a moment to finish closing the form before a command
        // that opens a container is executed.
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                player.performCommand(command);
            }
        }, 5L);
    }

    private void runMenuCommand(Player player, String menu) {
        // Open the DeluxeMenus menu through its own /dm command instead of a
        // player command. This avoids command conflicts (SkyXPets owns /pets)
        // and dynamic-command registration issues. Ten ticks give Geyser time
        // to finish closing the form before the chest GUI is sent.
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            String command = "dm open " + menu + " " + player.getName();
            if (!Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command)) {
                plugin.getLogger().warning("Could not dispatch Bedrock menu command: " + command);
            }
        }, 10L);
    }

    private String portalSummary() {
        StringBuilder builder = new StringBuilder();
        int count = 0;
        for (PrestigePortalManager.PrestigePortal portal : plugin.getPrestigePortalManager().getPortals().values()) {
            if (count > 0) {
                builder.append("§7, ");
            }
            builder.append("§eLv ").append(portal.getLevelRequirement());
            count++;
            if (count >= 5) {
                break;
            }
        }
        return builder.length() == 0 ? "§7-" : builder.toString();
    }

    private String zoneName(int zone) {
        FastTPManager.ZoneEntry entry = plugin.getFastTPManager().getZoneEntry(zone);
        if (entry == null || entry.block == null) {
            return "Zone " + zone;
        }
        String[] parts = entry.block.name().toLowerCase(Locale.ROOT).split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return builder.toString();
    }

    private String blockIcon(int zone) {
        FastTPManager.ZoneEntry entry = plugin.getFastTPManager().getZoneEntry(zone);
        if (entry == null || entry.block == null || entry.block == Material.AIR) {
            return "textures/items/paper";
        }
        Material material = entry.block;
        String name = material.name().toLowerCase(Locale.ROOT);
        switch (material) {
            case NETHER_QUARTZ_ORE:
                return "textures/blocks/quartz_ore";
            case QUARTZ_BLOCK:
                return "textures/blocks/quartz_block_side";
            case ANCIENT_DEBRIS:
                return "textures/blocks/ancient_debris_side";
            case LODESTONE:
                return "textures/blocks/lodestone_side";
            case END_STONE_BRICKS:
                return "textures/blocks/end_bricks";
            case EMERALD:
                return "textures/items/emerald";
            default:
                break;
        }
        if (name.startsWith("deepslate_")) {
            return "textures/blocks/deepslate/" + name;
        }
        String folder = material.isBlock() ? "blocks" : "items";
        return "textures/" + folder + "/" + name;
    }

    private String tr(Player player, String key, Object... arguments) {
        return lang.get(player, key, arguments);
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
