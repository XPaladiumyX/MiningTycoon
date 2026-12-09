package skyxnetwork.miningTycoon.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import skyxnetwork.miningTycoon.MiningTycoon;
import skyxnetwork.miningTycoon.data.PlayerData;
import skyxnetwork.miningTycoon.utils.ItemBuilder;

import java.util.ArrayList;
import java.util.List;

public class AdminGUINew implements Listener {

    private static MiningTycoon plugin;
    private static final NamespacedKey ADMIN_TARGET_KEY = new NamespacedKey("miningtycoon", "admin_target");

    public AdminGUINew(MiningTycoon plugin) {
        AdminGUINew.plugin = plugin;
    }

    // Main Menu
    public static void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8§lMiningTycoon Admin");

        inv.setItem(10, new ItemBuilder(Material.PLAYER_HEAD)
                .setName("&6&lPlayer Management")
                .setLore("&7Manage player data", "", "&e▸ View stats", "&e▸ Edit levels", "&e▸ Edit prestige")
                .build());

        inv.setItem(12, new ItemBuilder(Material.DIAMOND_PICKAXE)
                .setName("&b&lItem Management")
                .setLore("&7Manage all items", "", "&e▸ Edit pickaxes", "&e▸ Edit armor", "&e▸ Edit pets")
                .build());

        inv.setItem(14, new ItemBuilder(Material.BEACON)
                .setName("&d&lBoost Management")
                .setLore("&7Control global boosts", "", "&e▸ Start boost", "&e▸ View status", "&e▸ End boost")
                .build());

        inv.setItem(16, new ItemBuilder(Material.COMMAND_BLOCK)
                .setName("&c&lServer Settings")
                .setLore("&7Plugin configuration", "", "&e▸ Reload plugin", "&e▸ Save data", "&e▸ Statistics")
                .build());

        inv.setItem(26, new ItemBuilder(Material.BARRIER)
                .setName("&cClose")
                .build());

        player.openInventory(inv);
    }

    // Item Management Menu
    public static void openItemManagement(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8§lItem Management");

        inv.setItem(0, new ItemBuilder(Material.ARROW)
                .setName("&7← Back")
                .build());

        inv.setItem(11, new ItemBuilder(Material.DIAMOND_PICKAXE)
                .setName("&e&lPickaxes")
                .setLore(
                        "&7Total: &e" + plugin.getItemManager().getAllPickaxeIds().size(),
                        "",
                        "&e▸ Left Click &7to view all",
                        "&a▸ Right Click &7to create new"
                )
                .build());

        inv.setItem(13, new ItemBuilder(Material.LEATHER_CHESTPLATE)
                .setName("&b&lArmor")
                .setLore(
                        "&7Total: &e" + plugin.getItemManager().getAllArmorIds().size(),
                        "",
                        "&e▸ Left Click &7to view all",
                        "&a▸ Right Click &7to create new"
                )
                .build());

        inv.setItem(15, new ItemBuilder(Material.PLAYER_HEAD)
                .setName("&d&lPets")
                .setLore(
                        "&7Total: &e" + plugin.getItemManager().getAllPetIds().size(),
                        "",
                        "&e▸ Left Click &7to view all",
                        "&a▸ Right Click &7to create new"
                )
                .build());

        player.openInventory(inv);
    }

    // Pickaxe List
    public static void openPickaxeList(Player player, int page) {
        List<String> pickaxes = new ArrayList<>(plugin.getItemManager().getAllPickaxeIds());
        int totalPages = (int) Math.ceil(pickaxes.size() / 45.0);

        Inventory inv = Bukkit.createInventory(null, 54, "§8§lPickaxes (Page " + (page + 1) + "/" + totalPages + ")");

        inv.setItem(0, new ItemBuilder(Material.ARROW)
                .setName("&7← Back")
                .build());

        inv.setItem(8, new ItemBuilder(Material.EMERALD)
                .setName("&a&lCreate New Pickaxe")
                .setLore("&7Click to create a new pickaxe")
                .build());

        // Previous page
        if (page > 0) {
            inv.setItem(45, new ItemBuilder(Material.ARROW)
                    .setName("&7← Previous Page")
                    .build());
        }

        // Next page
        if (page < totalPages - 1) {
            inv.setItem(53, new ItemBuilder(Material.ARROW)
                    .setName("&7Next Page →")
                    .build());
        }

        // Display pickaxes for this page
        int startIndex = page * 45;
        int endIndex = Math.min(startIndex + 45, pickaxes.size());

        for (int i = startIndex; i < endIndex; i++) {
            String id = pickaxes.get(i);
            ItemStack pickaxe = plugin.getItemManager().getPickaxe(id);

            if (pickaxe != null) {
                ItemStack display = pickaxe.clone();
                ItemBuilder builder = new ItemBuilder(display.getType());

                List<String> lore = new ArrayList<>(display.getItemMeta().hasLore() ?
                        display.getItemMeta().getLore() : new ArrayList<>());
                lore.add("");
                lore.add("&7ID: &e" + id);
                lore.add("");
                lore.add("&e▸ Left Click &7to edit");
                lore.add("&c▸ Right Click &7to delete");
                lore.add("&a▸ Shift + Left &7to give yourself");

                builder.setLore(lore);
                inv.setItem(9 + (i - startIndex), builder.build());
            }
        }

        player.openInventory(inv);
    }

    // Armor List
    public static void openArmorList(Player player, int page) {
        List<String> armors = new ArrayList<>(plugin.getItemManager().getAllArmorIds());
        int totalPages = (int) Math.ceil(armors.size() / 45.0);

        Inventory inv = Bukkit.createInventory(null, 54, "§8§lArmor (Page " + (page + 1) + "/" + totalPages + ")");

        inv.setItem(0, new ItemBuilder(Material.ARROW)
                .setName("&7← Back")
                .build());

        inv.setItem(8, new ItemBuilder(Material.EMERALD)
                .setName("&a&lCreate New Armor")
                .setLore("&7Click to create new armor")
                .build());

        // Navigation
        if (page > 0) {
            inv.setItem(45, new ItemBuilder(Material.ARROW)
                    .setName("&7← Previous Page")
                    .build());
        }

        if (page < totalPages - 1) {
            inv.setItem(53, new ItemBuilder(Material.ARROW)
                    .setName("&7Next Page →")
                    .build());
        }

        // Display armor
        int startIndex = page * 45;
        int endIndex = Math.min(startIndex + 45, armors.size());

        for (int i = startIndex; i < endIndex; i++) {
            String id = armors.get(i);
            ItemStack armor = plugin.getItemManager().getArmor(id);

            if (armor != null) {
                ItemStack display = armor.clone();
                ItemBuilder builder = new ItemBuilder(display.getType());

                List<String> lore = new ArrayList<>(display.getItemMeta().hasLore() ?
                        display.getItemMeta().getLore() : new ArrayList<>());
                lore.add("");
                lore.add("&7ID: &e" + id);
                lore.add("");
                lore.add("&e▸ Left Click &7to edit");
                lore.add("&c▸ Right Click &7to delete");
                lore.add("&a▸ Shift + Left &7to give yourself");

                builder.setLore(lore);
                inv.setItem(9 + (i - startIndex), builder.build());
            }
        }

        player.openInventory(inv);
    }

    // Pet List
    public static void openPetList(Player player, int page) {
        List<String> pets = new ArrayList<>(plugin.getItemManager().getAllPetIds());
        int totalPages = (int) Math.ceil(pets.size() / 45.0);

        Inventory inv = Bukkit.createInventory(null, 54, "§8§lPets (Page " + (page + 1) + "/" + totalPages + ")");

        inv.setItem(0, new ItemBuilder(Material.ARROW)
                .setName("&7← Back")
                .build());

        inv.setItem(8, new ItemBuilder(Material.EMERALD)
                .setName("&a&lCreate New Pet")
                .setLore("&7Click to create a new pet")
                .build());

        // Navigation
        if (page > 0) {
            inv.setItem(45, new ItemBuilder(Material.ARROW)
                    .setName("&7← Previous Page")
                    .build());
        }

        if (page < totalPages - 1) {
            inv.setItem(53, new ItemBuilder(Material.ARROW)
                    .setName("&7Next Page →")
                    .build());
        }

        // Display pets
        int startIndex = page * 45;
        int endIndex = Math.min(startIndex + 45, pets.size());

        for (int i = startIndex; i < endIndex; i++) {
            String id = pets.get(i);
            ItemStack pet = plugin.getItemManager().getPet(id);

            if (pet != null) {
                ItemStack display = pet.clone();

                // Get the skull meta to preserve the texture
                if (display.getItemMeta() instanceof SkullMeta skullMeta) {
                    List<String> lore = new ArrayList<>(skullMeta.hasLore() ?
                            skullMeta.getLore() : new ArrayList<>());
                    lore.add("");
                    lore.add("&7ID: &e" + id);
                    lore.add("");
                    lore.add("&e▸ Left Click &7to edit");
                    lore.add("&c▸ Right Click &7to delete");
                    lore.add("&a▸ Shift + Left &7to give yourself");

                    skullMeta.setLore(skyxnetwork.miningTycoon.utils.ColorUtil.translate(lore));
                    display.setItemMeta(skullMeta);
                }

                inv.setItem(9 + (i - startIndex), display);
            }
        }

        player.openInventory(inv);
    }

    // Boost Management
    public static void openBoostManagement(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8§lBoost Management");

        inv.setItem(0, new ItemBuilder(Material.ARROW)
                .setName("&7← Back")
                .build());

        inv.setItem(10, new ItemBuilder(Material.EXPERIENCE_BOTTLE)
                .setName("&d&lStart EXP Boost")
                .setLore("&7Start a global EXP boost")
                .build());

        inv.setItem(12, new ItemBuilder(Material.GOLD_INGOT)
                .setName("&6&lStart Coins Boost")
                .setLore("&7Start a global coins boost")
                .build());

        inv.setItem(14, new ItemBuilder(Material.NETHER_STAR)
                .setName("&b&lStart Combined Boost")
                .setLore("&7Start EXP + Coins boost")
                .build());

        inv.setItem(16, new ItemBuilder(Material.REDSTONE_BLOCK)
                .setName("&c&lStop Current Boost")
                .setLore("&7Stop the active boost")
                .build());

        if (plugin.getBoostManager().isBoostActive()) {
            inv.setItem(22, new ItemBuilder(Material.LIME_DYE)
                    .setName("&a&lBoost Active")
                    .setLore(
                            "&7Type: &e" + plugin.getBoostManager().getBoostType(),
                            "&7Time Left: &e" + plugin.getBoostManager().getTimeRemaining() + "s"
                    )
                    .build());
        } else {
            inv.setItem(22, new ItemBuilder(Material.GRAY_DYE)
                    .setName("&c&lNo Active Boost")
                    .build());
        }

        player.openInventory(inv);
    }

    // Player Management
    public static void openPlayerManagement(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8§lPlayer Management");

        inv.setItem(0, new ItemBuilder(Material.ARROW)
                .setName("&7← Back")
                .build());

        inv.setItem(11, new ItemBuilder(Material.COMPASS)
                .setName("&a&lOnline Players")
                .setLore("&7View and manage online players")
                .build());

        player.openInventory(inv);
    }

    // Online Players
    public static void openOnlinePlayers(Player admin) {
        Inventory inv = Bukkit.createInventory(null, 54, "§8§lOnline Players");

        inv.setItem(0, new ItemBuilder(Material.ARROW)
                .setName("&7← Back")
                .build());

        int slot = 10;
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (slot >= 44) break;

            PlayerData data = plugin.getPlayerDataManager().getPlayerData(onlinePlayer);

            ItemStack head = new ItemBuilder(Material.PLAYER_HEAD)
                    .setName("&e" + onlinePlayer.getName())
                    .setLore(
                            "&7Level: &6" + data.getLevel(),
                            "&7Prestige: &d" + data.getPrestige(),
                            "&7Experience: &b" + String.format("%.0f", data.getExperience()),
                            "",
                            "&eClick to manage player"
                    )
                    .build();
            org.bukkit.inventory.meta.ItemMeta meta = head.getItemMeta();
            if (meta != null) {
                meta.getPersistentDataContainer().set(ADMIN_TARGET_KEY, PersistentDataType.STRING,
                        onlinePlayer.getUniqueId().toString());
                head.setItemMeta(meta);
            }
            inv.setItem(slot, head);
            slot++;
        }

        admin.openInventory(inv);
    }

    // Manage a single online player
    public static void openPlayerManage(Player admin, Player target) {
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
        Inventory inv = Bukkit.createInventory(null, 36, "§8§lManage " + target.getName());

        inv.setItem(0, new ItemBuilder(Material.ARROW)
                .setName("&7← Back")
                .build());

        inv.setItem(10, new ItemBuilder(Material.EXPERIENCE_BOTTLE)
                .setName("&a&lLevel +10")
                .setLore("&7Current: &6" + data.getLevel(),
                        "&7Max: &6" + plugin.getConfig().getInt("settings.max-level", 2100))
                .build());
        inv.setItem(11, new ItemBuilder(Material.LIME_DYE)
                .setName("&a&lLevel +1")
                .setLore("&7Current: &6" + data.getLevel())
                .build());
        inv.setItem(12, new ItemBuilder(Material.RED_DYE)
                .setName("&c&lLevel -10")
                .setLore("&7Current: &6" + data.getLevel())
                .build());
        inv.setItem(13, new ItemBuilder(Material.BARRIER)
                .setName("&c&lReset Level")
                .setLore("&7Set level to 1", "&7and EXP to 0")
                .build());
        inv.setItem(14, new ItemBuilder(Material.NETHER_STAR)
                .setName("&d&lPrestige +1")
                .setLore("&7Current: &d" + data.getPrestige())
                .build());
        inv.setItem(15, new ItemBuilder(Material.TNT)
                .setName("&c&lReset Prestige")
                .setLore("&7Set prestige to 0")
                .build());
        inv.setItem(16, new ItemBuilder(Material.NAME_TAG)
                .setName("&e&lToggle Staff Mode")
                .setLore("&7Current: &f" + data.getPlayerMode(),
                        "&7Staff mode = no mining rewards")
                .build());
        inv.setItem(24, new ItemBuilder(Material.ENDER_PEARL)
                .setName("&b&lTeleport to Player")
                .setLore("&7Only works while the target is online")
                .build());
        inv.setItem(26, new ItemBuilder(Material.CHEST)
                .setName("&6&lOnline Players")
                .setLore("&7Back to the player list")
                .build());

        admin.openInventory(inv);
    }

    private static void handlePlayerManageClick(Player admin, String title, int slot) {
        String targetName = title.substring("§8§lManage ".length());
        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            admin.sendMessage("§cThat player is no longer online.");
            openOnlinePlayers(admin);
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(target);
        int maxLevel = plugin.getConfig().getInt("settings.max-level", 2100);

        switch (slot) {
            case 0, 26 -> openOnlinePlayers(admin);
            case 10 -> setLevel(admin, target, data, Math.min(maxLevel, data.getLevel() + 10));
            case 11 -> setLevel(admin, target, data, Math.min(maxLevel, data.getLevel() + 1));
            case 12 -> setLevel(admin, target, data, Math.max(1, data.getLevel() - 10));
            case 13 -> setLevel(admin, target, data, 1);
            case 14 -> {
                data.addPrestige(1);
                plugin.getDataStorage().savePlayerData(target.getUniqueId(), data);
                admin.sendMessage("§aPrestige of " + target.getName() + " is now " + data.getPrestige() + ".");
                openPlayerManage(admin, target);
            }
            case 15 -> {
                data.setPrestige(0);
                plugin.getDataStorage().savePlayerData(target.getUniqueId(), data);
                admin.sendMessage("§aPrestige of " + target.getName() + " reset to 0.");
                openPlayerManage(admin, target);
            }
            case 16 -> {
                boolean staff = !data.getPlayerMode().equals("staff");
                data.setPlayerMode(staff ? "staff" : "player");
                plugin.getDataStorage().savePlayerData(target.getUniqueId(), data);
                admin.sendMessage("§a" + target.getName() + " is now in "
                        + (staff ? "staff" : "player") + " mode.");
                openPlayerManage(admin, target);
            }
            case 24 -> {
                admin.teleport(target);
                admin.sendMessage("§aTeleported to " + target.getName() + ".");
                openPlayerManage(admin, target);
            }
            default -> {
                // Decorative slot.
            }
        }
    }

    private static void setLevel(Player admin, Player target, PlayerData data, int level) {
        int maxLevel = plugin.getConfig().getInt("settings.max-level", 2100);
        int clamped = Math.max(1, Math.min(maxLevel, level));
        data.setLevel(clamped);
        data.setExperience(0);
        data.setExperienceNeeded(expNeededForLevel(clamped));
        plugin.getDataStorage().savePlayerData(target.getUniqueId(), data);
        admin.sendMessage("§aLevel of " + target.getName() + " set to " + clamped + ".");
        openPlayerManage(admin, target);
    }

    private static double expNeededForLevel(int level) {
        double needed = 100.0;
        double multiplier = plugin.getConfig().getDouble("settings.level-up-multiplier", 1.06);
        for (int i = 1; i < level; i++) {
            needed *= multiplier;
        }
        return needed;
    }

    // Server Settings
    public static void openServerSettings(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§8§lServer Settings");

        inv.setItem(0, new ItemBuilder(Material.ARROW)
                .setName("&7← Back")
                .build());

        inv.setItem(11, new ItemBuilder(Material.BOOK)
                .setName("&e&lReload Plugin")
                .setLore("&7Reload configuration and items")
                .build());

        inv.setItem(13, new ItemBuilder(Material.WRITABLE_BOOK)
                .setName("&a&lSave All Data")
                .setLore("&7Save all player data to disk")
                .build());

        inv.setItem(15, new ItemBuilder(Material.KNOWLEDGE_BOOK)
                .setName("&b&lView Statistics")
                .setLore(
                        "&7Total Players: &e" + plugin.getPlayerDataManager().getAllPlayerData().size(),
                        "&7Online Players: &e" + Bukkit.getOnlinePlayers().size(),
                        "&7Pickaxes: &e" + plugin.getItemManager().getAllPickaxeIds().size(),
                        "&7Armor: &e" + plugin.getItemManager().getAllArmorIds().size(),
                        "&7Pets: &e" + plugin.getItemManager().getAllPetIds().size()
                )
                .build());

        player.openInventory(inv);
    }

    // Event Handler
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();

        if (!title.startsWith("§8§l")) return;

        event.setCancelled(true);

        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) {
            return;
        }

        handleClick(player, title, event.getSlot(), event.getClick());
    }

    private static void handleClick(Player player, String title, int slot, ClickType clickType) {
        // Main Menu
        if (title.equals("§8§lMiningTycoon Admin")) {
            switch (slot) {
                case 10:
                    openPlayerManagement(player);
                    break;
                case 12:
                    openItemManagement(player);
                    break;
                case 14:
                    openBoostManagement(player);
                    break;
                case 16:
                    openServerSettings(player);
                    break;
                case 26:
                    player.closeInventory();
                    break;
            }
        }
        // Item Management
        else if (title.equals("§8§lItem Management")) {
            switch (slot) {
                case 0:
                    openMainMenu(player);
                    break;
                case 11:
                    if (clickType == ClickType.LEFT) {
                        openPickaxeList(player, 0);
                    } else if (clickType == ClickType.RIGHT) {
                        player.sendMessage("§7[§6Admin§7] §eItem creation GUI coming soon!");
                        player.sendMessage("§7[§6Admin§7] §eFor now, edit items/pickaxes.yml and use /miningtycoon reload");
                    }
                    break;
                case 13:
                    if (clickType == ClickType.LEFT) {
                        openArmorList(player, 0);
                    } else if (clickType == ClickType.RIGHT) {
                        player.sendMessage("§7[§6Admin§7] §eItem creation GUI coming soon!");
                        player.sendMessage("§7[§6Admin§7] §eFor now, edit items/armor.yml and use /miningtycoon reload");
                    }
                    break;
                case 15:
                    if (clickType == ClickType.LEFT) {
                        openPetList(player, 0);
                    } else if (clickType == ClickType.RIGHT) {
                        player.sendMessage("§7[§6Admin§7] §eItem creation GUI coming soon!");
                        player.sendMessage("§7[§6Admin§7] §eFor now, edit items/pets.yml and use /miningtycoon reload");
                    }
                    break;
            }
        }
        // Pickaxe List
        else if (title.startsWith("§8§lPickaxes")) {
            handlePickaxeListClick(player, title, slot, clickType);
        }
        // Armor List
        else if (title.startsWith("§8§lArmor")) {
            handleArmorListClick(player, title, slot, clickType);
        }
        // Pet List
        else if (title.startsWith("§8§lPets")) {
            handlePetListClick(player, title, slot, clickType);
        }
        // Boost Management
        else if (title.equals("§8§lBoost Management")) {
            handleBoostClick(player, slot);
        }
        // Player Management
        else if (title.equals("§8§lPlayer Management")) {
            if (slot == 0) openMainMenu(player);
            else if (slot == 11) openOnlinePlayers(player);
        }
        // Online Players
        else if (title.equals("§8§lOnline Players")) {
            if (slot == 0) {
                openPlayerManagement(player);
                return;
            }
            ItemStack clicked = player.getOpenInventory().getTopInventory().getItem(slot);
            if (clicked == null || clicked.getItemMeta() == null) return;
            String uuid = clicked.getItemMeta().getPersistentDataContainer()
                    .get(ADMIN_TARGET_KEY, PersistentDataType.STRING);
            if (uuid == null) return;
            Player target = Bukkit.getPlayer(java.util.UUID.fromString(uuid));
            if (target == null) {
                player.sendMessage("§cThat player is no longer online.");
                openOnlinePlayers(player);
                return;
            }
            openPlayerManage(player, target);
        }
        // Managed player
        else if (title.startsWith("§8§lManage ")) {
            handlePlayerManageClick(player, title, slot);
        }
        // Server Settings
        else if (title.equals("§8§lServer Settings")) {
            handleServerSettingsClick(player, slot);
        }
    }

    private static void handlePickaxeListClick(Player player, String title, int slot, ClickType clickType) {
        if (slot == 0) {
            openItemManagement(player);
            return;
        }

        if (slot == 8) {
            player.sendMessage("§7[§6Admin§7] §eItem creation coming soon!");
            return;
        }

        // Handle pagination
        if (slot == 45) {
            // Previous page
            int currentPage = extractPage(title);
            if (currentPage > 0) {
                openPickaxeList(player, currentPage - 1);
            }
            return;
        }

        if (slot == 53) {
            // Next page
            int currentPage = extractPage(title);
            openPickaxeList(player, currentPage + 1);
            return;
        }

        // Handle item clicks
        if (slot >= 9 && slot < 54) {
            ItemStack clicked = player.getOpenInventory().getTopInventory().getItem(slot);
            if (clicked == null || !clicked.hasItemMeta()) return;

            List<String> lore = clicked.getItemMeta().getLore();
            if (lore == null) return;

            String id = null;
            for (String line : lore) {
                if (line.startsWith("§7ID: §e")) {
                    id = line.substring(8);
                    break;
                }
            }

            if (id == null) return;

            if (clickType == ClickType.LEFT) {
                player.sendMessage("§7[§6Admin§7] §eEditing " + id);
                player.sendMessage("§7[§6Admin§7] §eEdit items/pickaxes.yml and use /miningtycoon reload");
                player.closeInventory();
            } else if (clickType == ClickType.RIGHT) {
                try {
                    plugin.getItemManager().deletePickaxe(id);
                    player.sendMessage("§7[§6Admin§7] §aDeleted pickaxe: " + id);
                    openPickaxeList(player, extractPage(title));
                } catch (Exception e) {
                    player.sendMessage("§7[§6Admin§7] §cFailed to delete: " + e.getMessage());
                }
            } else if (clickType == ClickType.SHIFT_LEFT) {
                ItemStack item = plugin.getItemManager().getPickaxe(id);
                if (item != null) {
                    player.getInventory().addItem(item);
                    player.sendMessage("§7[§6Admin§7] §aGave you: " + id);
                }
            }
        }
    }

    private static void handleArmorListClick(Player player, String title, int slot, ClickType clickType) {
        if (slot == 0) {
            openItemManagement(player);
            return;
        }

        if (slot == 8) {
            player.sendMessage("§7[§6Admin§7] §eItem creation coming soon!");
            return;
        }

        if (slot == 45) {
            int currentPage = extractPage(title);
            if (currentPage > 0) {
                openArmorList(player, currentPage - 1);
            }
            return;
        }

        if (slot == 53) {
            int currentPage = extractPage(title);
            openArmorList(player, currentPage + 1);
            return;
        }

        if (slot >= 9 && slot < 54) {
            ItemStack clicked = player.getOpenInventory().getTopInventory().getItem(slot);
            if (clicked == null || !clicked.hasItemMeta()) return;

            List<String> lore = clicked.getItemMeta().getLore();
            if (lore == null) return;

            String id = null;
            for (String line : lore) {
                if (line.startsWith("§7ID: §e")) {
                    id = line.substring(8);
                    break;
                }
            }

            if (id == null) return;

            if (clickType == ClickType.LEFT) {
                player.sendMessage("§7[§6Admin§7] §eEditing " + id);
                player.sendMessage("§7[§6Admin§7] §eEdit items/armor.yml and use /miningtycoon reload");
                player.closeInventory();
            } else if (clickType == ClickType.RIGHT) {
                try {
                    plugin.getItemManager().deleteArmor(id);
                    player.sendMessage("§7[§6Admin§7] §aDeleted armor: " + id);
                    openArmorList(player, extractPage(title));
                } catch (Exception e) {
                    player.sendMessage("§7[§6Admin§7] §cFailed to delete: " + e.getMessage());
                }
            } else if (clickType == ClickType.SHIFT_LEFT) {
                ItemStack item = plugin.getItemManager().getArmor(id);
                if (item != null) {
                    player.getInventory().addItem(item);
                    player.sendMessage("§7[§6Admin§7] §aGave you: " + id);
                }
            }
        }
    }

    private static void handlePetListClick(Player player, String title, int slot, ClickType clickType) {
        if (slot == 0) {
            openItemManagement(player);
            return;
        }

        if (slot == 8) {
            player.sendMessage("§7[§6Admin§7] §eItem creation coming soon!");
            return;
        }

        if (slot == 45) {
            int currentPage = extractPage(title);
            if (currentPage > 0) {
                openPetList(player, currentPage - 1);
            }
            return;
        }

        if (slot == 53) {
            int currentPage = extractPage(title);
            openPetList(player, currentPage + 1);
            return;
        }

        if (slot >= 9 && slot < 54) {
            ItemStack clicked = player.getOpenInventory().getTopInventory().getItem(slot);
            if (clicked == null || !clicked.hasItemMeta()) return;

            List<String> lore = clicked.getItemMeta().getLore();
            if (lore == null) return;

            String id = null;
            for (String line : lore) {
                if (line.startsWith("§7ID: §e")) {
                    id = line.substring(8);
                    break;
                }
            }

            if (id == null) return;

            if (clickType == ClickType.LEFT) {
                player.sendMessage("§7[§6Admin§7] §eEditing " + id);
                player.sendMessage("§7[§6Admin§7] §eEdit items/pets.yml and use /miningtycoon reload");
                player.closeInventory();
            } else if (clickType == ClickType.RIGHT) {
                try {
                    plugin.getItemManager().deletePet(id);
                    player.sendMessage("§7[§6Admin§7] §aDeleted pet: " + id);
                    openPetList(player, extractPage(title));
                } catch (Exception e) {
                    player.sendMessage("§7[§6Admin§7] §cFailed to delete: " + e.getMessage());
                }
            } else if (clickType == ClickType.SHIFT_LEFT) {
                ItemStack item = plugin.getItemManager().getPet(id);
                if (item != null) {
                    player.getInventory().addItem(item);
                    player.sendMessage("§7[§6Admin§7] §aGave you: " + id);
                }
            }
        }
    }

    private static void handleBoostClick(Player player, int slot) {
        switch (slot) {
            case 0:
                openMainMenu(player);
                break;
            case 10:
                plugin.getBoostManager().startBoost("exp", player);
                player.closeInventory();
                player.sendMessage("§aGlobal EXP boost started!");
                break;
            case 12:
                plugin.getBoostManager().startBoost("coins", player);
                player.closeInventory();
                player.sendMessage("§aGlobal Coins boost started!");
                break;
            case 14:
                plugin.getBoostManager().startBoost("both", player);
                player.closeInventory();
                player.sendMessage("§aGlobal Combined boost started!");
                break;
            case 16:
            case 22:
                if (plugin.getBoostManager().isBoostActive()) {
                    plugin.getBoostManager().endBoost();
                    player.sendMessage("§aGlobal boost has been stopped!");
                    openBoostManagement(player);
                } else {
                    player.sendMessage("§cNo active boost to stop!");
                }
                break;
        }
    }

    private static void handleServerSettingsClick(Player player, int slot) {
        switch (slot) {
            case 0:
                openMainMenu(player);
                break;
            case 11:
                plugin.reloadConfig();
                plugin.getZoneManager().reload();
                plugin.getMineManager().reload();
                plugin.getItemManager().loadAllItems();
                plugin.getPrestigePortalManager().reload();
                plugin.getPrestigeManager().reload();
                plugin.getAreaGateManager().reload();
                plugin.getCommunityGeneratorConfig().reload();
                plugin.getFastTPManager().reload();
                plugin.getAfkManager().reload();
                plugin.getDataStorage().saveAllData();
                player.sendMessage("§aPlugin reloaded successfully!");
                player.closeInventory();
                break;
            case 13:
                plugin.getDataStorage().saveAllData();
                player.sendMessage("§aAll player data saved!");
                player.closeInventory();
                break;
            case 15:
                // Just display stats, no action needed
                break;
        }
    }

    private static int extractPage(String title) {
        try {
            String[] parts = title.split("Page ");
            if (parts.length > 1) {
                String pageStr = parts[1].split("/")[0];
                return Integer.parseInt(pageStr) - 1;
            }
        } catch (Exception e) {
            // Ignore
        }
        return 0;
    }
}