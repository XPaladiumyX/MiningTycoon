package skyxnetwork.miningTycoon;

import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import skyxnetwork.miningTycoon.bedrock.BedrockCommandListener;
import skyxnetwork.miningTycoon.bedrock.BedrockSupport;
import skyxnetwork.miningTycoon.commands.*;
import skyxnetwork.miningTycoon.data.DataStorage;
import skyxnetwork.miningTycoon.gui.AdminGUINew;
import skyxnetwork.miningTycoon.gui.CollectionLogGUI;
import skyxnetwork.miningTycoon.gui.DailyContractGUI;
import skyxnetwork.miningTycoon.gui.LeaderboardGUI;
import skyxnetwork.miningTycoon.gui.MineMasteryGUI;
import skyxnetwork.miningTycoon.gui.NativeMenuGUI;
import skyxnetwork.miningTycoon.gui.PetLevelGUI;
import skyxnetwork.miningTycoon.gui.PickaxeSpecializationGUI;
import skyxnetwork.miningTycoon.gui.MyStatsGUI;
import skyxnetwork.miningTycoon.gui.RebirthForgeGUI;
import skyxnetwork.miningTycoon.gui.ZentiumShopGUI;
import skyxnetwork.miningTycoon.gui.PrestigePortalGUI;
import skyxnetwork.miningTycoon.listeners.AFKActivityListener;
import skyxnetwork.miningTycoon.listeners.BlockBreakListener;
import skyxnetwork.miningTycoon.listeners.BlockPlaceListener;
import skyxnetwork.miningTycoon.listeners.BoostItemListener;
import skyxnetwork.miningTycoon.listeners.CollectionLogListener;
import skyxnetwork.miningTycoon.listeners.CommunityGeneratorListener;
import skyxnetwork.miningTycoon.listeners.DropListener;
import skyxnetwork.miningTycoon.listeners.InventoryClickListener;
import skyxnetwork.miningTycoon.listeners.PlayerJoinListener;
import skyxnetwork.miningTycoon.listeners.PlayerMoveListener;
import skyxnetwork.miningTycoon.listeners.PortalListener;
import skyxnetwork.miningTycoon.listeners.PrestigePortalListener;
import skyxnetwork.miningTycoon.managers.*;
import skyxnetwork.miningTycoon.placeholders.MiningTycoonPlaceholders;
import skyxnetwork.miningTycoon.tasks.AFKRewardTask;
import skyxnetwork.miningTycoon.tasks.AFKCheckTask;
import skyxnetwork.miningTycoon.tasks.AutoSaveTask;
import skyxnetwork.miningTycoon.tasks.LevelCheckTask;
import skyxnetwork.miningTycoon.tasks.MiningHasteTask;
import skyxnetwork.miningTycoon.tasks.RegionTimeTask;
import skyxnetwork.miningTycoon.config.CommunityGeneratorConfig;
import skyxnetwork.miningTycoon.utils.ConfigUtil;

public final class MiningTycoon extends JavaPlugin {

    private static MiningTycoon instance;

    // Managers
    private PlayerDataManager playerDataManager;
    private BoostManager boostManager;
    private AFKManager afkManager;
    private PrestigeManager prestigeManager;
    private PrestigePortalManager prestigePortalManager;
    private ZoneManager zoneManager;
    private MineManager mineManager;
    private WorldGuardManager worldGuardManager;
    private DataStorage dataStorage;
    private ItemManager itemManager;
    private EconomyManager economyManager;
    private PermissionCommand permissionCommand;
    private AreaGateManager areaGateManager;
    private CommunityGeneratorConfig communityGeneratorConfig;
    private FastTPManager fastTPManager;
    private BedrockSupport bedrockSupport;
    private NativeMenuGUI nativeMenuGUI;
    private ValidationService validationService;
    private CollectionLogManager collectionLogManager;
    private CollectionLogGUI collectionLogGUI;
    private LeaderboardService leaderboardService;
    private LeaderboardGUI leaderboardGUI;
    private MineMasteryManager mineMasteryManager;
    private MineMasteryGUI mineMasteryGUI;
    private DailyContractManager dailyContractManager;
    private DailyContractGUI dailyContractGUI;
    private PetLevelManager petLevelManager;
    private PetLevelGUI petLevelGUI;
    private ArmorSetBonusManager armorSetBonusManager;
    private PickaxeSpecializationManager pickaxeSpecializationManager;
    private PickaxeSpecializationGUI pickaxeSpecializationGUI;
    private ZentiumShopManager zentiumShopManager;
    private ZentiumShopGUI zentiumShopGUI;
    private RebirthForgeManager rebirthForgeManager;
    private RebirthForgeGUI rebirthForgeGUI;
    private MiningBonusManager miningBonusManager;
    private PlayerStatsService playerStatsService;
    private MyStatsGUI myStatsGUI;

    // GUI
    private PrestigePortalGUI prestigePortalGUI;

    // Tab Completer
    private MiningTycoonTabCompleter tabCompleter;

    @Override
    public void onEnable() {
        instance = this;

        getLogger().info("====================================");
        getLogger().info("  MiningTycoon v" + getDescription().getVersion());
        getLogger().info("  By XPaladiumyX");
        getLogger().info("  Starting plugin...");
        getLogger().info("====================================");

        // Load configurations
        saveDefaultConfig();
        ConfigUtil.loadConfigurations(this);

        // Create items directory structure
        createItemsDirectory();

        // ✅ Fix /lobby : enregistrement du canal plugin messaging pour Velocity/BungeeCord
        getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");

        // Initialize managers
        dataStorage = new DataStorage(this);
        playerDataManager = new PlayerDataManager(this);
        economyManager = new EconomyManager(this);
        boostManager = new BoostManager(this);
        afkManager = new AFKManager(this);
        worldGuardManager = new WorldGuardManager(this);
        prestigeManager = new PrestigeManager(this);
        prestigePortalManager = new PrestigePortalManager(this);
        zoneManager = new ZoneManager(this);
        mineManager = new MineManager(this);
        itemManager = new ItemManager(this);
        areaGateManager = new AreaGateManager(this);
        fastTPManager = new FastTPManager(this);
        communityGeneratorConfig = new CommunityGeneratorConfig(this);
        collectionLogManager = new CollectionLogManager(this);
        armorSetBonusManager = new ArmorSetBonusManager(this);
        pickaxeSpecializationManager = new PickaxeSpecializationManager(this);
        zentiumShopManager = new ZentiumShopManager(this);
        rebirthForgeManager = new RebirthForgeManager(this);
        miningBonusManager = new MiningBonusManager(this);
        playerStatsService = new PlayerStatsService(this);
        leaderboardService = new LeaderboardService(this);
        mineMasteryManager = new MineMasteryManager(this);
        dailyContractManager = new DailyContractManager(this);
        petLevelManager = new PetLevelManager(this);

        // Initialize GUI and optional Bedrock form bridge.
        prestigePortalGUI = new PrestigePortalGUI(this);
        collectionLogGUI = new CollectionLogGUI(this);
        leaderboardGUI = new LeaderboardGUI(this);
        mineMasteryGUI = new MineMasteryGUI(this);
        dailyContractGUI = new DailyContractGUI(this);
        petLevelGUI = new PetLevelGUI(this);
        pickaxeSpecializationGUI = new PickaxeSpecializationGUI(this);
        zentiumShopGUI = new ZentiumShopGUI(this);
        rebirthForgeGUI = new RebirthForgeGUI(this);
        myStatsGUI = new MyStatsGUI(this);
        nativeMenuGUI = new NativeMenuGUI(this);
        bedrockSupport = new BedrockSupport(this);
        validationService = new ValidationService(this);

        // Register listeners
        registerListeners();

        // Register commands
        registerCommands();

        // Start tasks
        startTasks();

        // Load all saved player data for leaderboards
        dataStorage.loadAllSavedPlayerData();
        // Worlds (Multiverse) may load after plugin enable; validate once they
        // are available so portal/world checks do not report false warnings.
        Bukkit.getScheduler().runTaskLater(this, validationService::validateAndLog, 100L);
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new MiningTycoonPlaceholders(this).register();
            getLogger().info("PlaceholderAPI expansion registered!");
        } else {
            getLogger().warning("PlaceholderAPI not found! Placeholders will not work.");
        }

        getLogger().info("MiningTycoon enabled successfully!");
        getLogger().info("Loaded " + itemManager.getAllPickaxeIds().size() + " pickaxes, " +
                itemManager.getAllArmorIds().size() + " armor pieces, and " +
                itemManager.getAllPetIds().size() + " pets");
        getLogger().info("Economy system: " + economyManager.getEconomyType());
    }

    @Override
    public void onDisable() {
        // Wait for queued autosaves, then write a final synchronous snapshot.
        if (dataStorage != null) {
            dataStorage.shutdown();
            dataStorage.saveAllData();
        }
        if (afkManager != null) {
            afkManager.saveAfkData();
        }

        // Unregister the plugin messaging channel cleanly.
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, "BungeeCord");

        // Stop all tasks
        Bukkit.getScheduler().cancelTasks(this);

        getLogger().info("MiningTycoon disabled successfully!");
    }

    private void createItemsDirectory() {
        java.io.File itemsDir = new java.io.File(getDataFolder(), "items");
        if (!itemsDir.exists()) {
            itemsDir.mkdirs();
            getLogger().info("Created items directory");
        }
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new BlockBreakListener(this), this);
        pm.registerEvents(new PlayerJoinListener(this), this);
        pm.registerEvents(new PlayerMoveListener(this), this);
        pm.registerEvents(new BedrockCommandListener(this), this);
        pm.registerEvents(new InventoryClickListener(this), this);
        pm.registerEvents(new DropListener(this), this);
        pm.registerEvents(new AFKActivityListener(this), this);
        pm.registerEvents(new CollectionLogListener(this), this);
        pm.registerEvents(new PrestigePortalListener(this), this);
        pm.registerEvents(prestigePortalGUI, this);
        pm.registerEvents(collectionLogGUI, this);
        pm.registerEvents(leaderboardGUI, this);
        pm.registerEvents(mineMasteryGUI, this);
        pm.registerEvents(dailyContractGUI, this);
        pm.registerEvents(petLevelGUI, this);
        pm.registerEvents(pickaxeSpecializationGUI, this);
        pm.registerEvents(zentiumShopGUI, this);
        pm.registerEvents(rebirthForgeGUI, this);
        pm.registerEvents(myStatsGUI, this);
        pm.registerEvents(nativeMenuGUI, this);
        pm.registerEvents(new BlockPlaceListener(this), this);
        pm.registerEvents(new AdminGUINew(this), this);
        pm.registerEvents(new PortalListener(this), this); // END PORTAL LISTENER DONT REMOVE

        // Community Generator
        pm.registerEvents(new CommunityGeneratorListener(this, communityGeneratorConfig), this);

        // Boost Items
        pm.registerEvents(new BoostItemListener(this), this);

        getLogger().info("Registered all event listeners");
    }

    private void registerCommands() {
        // Initialize tab completer
        tabCompleter = new MiningTycoonTabCompleter(this);

        // Player commands
        getCommand("level").setExecutor(new LevelCommand(this));
        getCommand("prestige").setExecutor(new PrestigeCommand(this));
        getCommand("afk").setExecutor(new AFKCommand(this));
        getCommand("afk").setTabCompleter(tabCompleter);
        getCommand("fasttp").setExecutor(new FastTeleportCommand(this));
        getCommand("fasttp").setTabCompleter(tabCompleter);
        getCommand("droptoggle").setExecutor(new DropToggleCommand(this));
        getCommand("levelsound").setExecutor(new LevelSoundCommand(this));
        getCommand("booststatus").setExecutor(new BoostStatusCommand(this));
        getCommand("mode").setExecutor(new ModeCommand(this));
        getCommand("index").setExecutor(new IndexCommand(this));
        getCommand("lobby").setExecutor(new LobbyCommand(this));
        getCommand("multiplier").setExecutor(new MultiplierCommand(this));

        // Admin commands
        getCommand("admin").setExecutor(new AdminCommand(this));
        getCommand("giveitem").setExecutor(new GiveItemCommand(this));

        
        getCommand("giveitem").setTabCompleter(tabCompleter);
        getCommand("givearmor").setExecutor(new GiveArmorCommand(this));
        getCommand("givearmor").setTabCompleter(tabCompleter);
        getCommand("givepet").setExecutor(new GivePetCommand(this));
        getCommand("givepet").setTabCompleter(tabCompleter);
        getCommand("leveladmin").setExecutor(new LevelAdminCommand(this));
        getCommand("leveladmin").setTabCompleter(tabCompleter);
        getCommand("multiplieradmin").setExecutor(new MultiplierAdminCommand(this));
        getCommand("multiplieradmin").setTabCompleter(tabCompleter);
        getCommand("prestigeadmin").setExecutor(new PrestigeAdminCommand(this));
        getCommand("prestigeadmin").setTabCompleter(tabCompleter);
        getCommand("givemenu").setExecutor(new GiveMenuCommand(this));
        getCommand("menu").setExecutor(new MenuCommand(this));
        getCommand("collection").setExecutor(new CollectionCommand(this));
        getCommand("leaderboard").setExecutor(new LeaderboardCommand(this));
        getCommand("mastery").setExecutor(new MasteryCommand(this));
        getCommand("contracts").setExecutor(new DailyContractCommand(this));
        getCommand("petlevels").setExecutor(new PetLevelCommand(this));
        getCommand("specialize").setExecutor(new PickaxeSpecializationCommand(this));
        getCommand("zshop").setExecutor(new ZentiumShopCommand(this));
        getCommand("reforge").setExecutor(new RebirthForgeCommand(this));
        getCommand("mystats").setExecutor(new MyStatsCommand(this));

        // Permission management
        permissionCommand = new PermissionCommand(this);
        getCommand("permconfig").setExecutor(permissionCommand);
        getCommand("permconfig").setTabCompleter(tabCompleter);

        // Main plugin command and the standalone wipe command.
        MiningTycoonWipeCommand wipeCommand = new MiningTycoonWipeCommand(this);
        getCommand("mtwipe").setExecutor(wipeCommand);
        getCommand("mtwipe").setTabCompleter(wipeCommand);
        getCommand("miningtycoon").setExecutor(new MiningTycoonCommand(this, wipeCommand));
        getCommand("miningtycoon").setTabCompleter(tabCompleter);

        getLogger().info("Registered all commands with tab completion");
    }

    private void startTasks() {
        new LevelCheckTask(this).runTaskTimer(this, 20L, 20L);
        new RegionTimeTask(this).runTaskTimer(this, 100L, 100L);
        new AFKRewardTask(this).runTaskTimer(this, 1L, 1L);
        new AFKCheckTask(this).runTaskTimer(this, 20L, 20L);
        new MiningHasteTask(this).runTaskTimer(this, 40L, 20L);

        long autoSaveMinutes = getConfig().getLong("settings.auto-save-minutes", 5L);
        if (autoSaveMinutes > 0) {
            long ticks = autoSaveMinutes * 60L * 20L;
            new AutoSaveTask(this).runTaskTimer(this, ticks, ticks);
            getLogger().info("Player-data autosave enabled every " + autoSaveMinutes + " minute(s)");
        }

        getLogger().info("Started all scheduled tasks");
    }

    // Getters for managers
    public static MiningTycoon getInstance() {
        return instance;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public BoostManager getBoostManager() {
        return boostManager;
    }

    public AFKManager getAfkManager() {
        return afkManager;
    }

    public PrestigeManager getPrestigeManager() {
        return prestigeManager;
    }

    public PrestigePortalManager getPrestigePortalManager() {
        return prestigePortalManager;
    }

    public PrestigePortalGUI getPrestigePortalGUI() {
        return prestigePortalGUI;
    }

    public ZoneManager getZoneManager() {
        return zoneManager;
    }

    public MineManager getMineManager() {
        return mineManager;
    }

    public WorldGuardManager getWorldGuardManager() {
        return worldGuardManager;
    }

    public DataStorage getDataStorage() {
        return dataStorage;
    }

    public ItemManager getItemManager() {
        return itemManager;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public PermissionCommand getPermissionCommand() {
        return permissionCommand;
    }

    public AreaGateManager getAreaGateManager() {
        return areaGateManager;
    }

    public CommunityGeneratorConfig getCommunityGeneratorConfig() {
        return communityGeneratorConfig;
    }

    public FastTPManager getFastTPManager() {
        return fastTPManager;
    }

    public BedrockSupport getBedrockSupport() {
        return bedrockSupport;
    }

    public NativeMenuGUI getNativeMenuGUI() {
        return nativeMenuGUI;
    }

    public ValidationService getValidationService() {
        return validationService;
    }

    public CollectionLogManager getCollectionLogManager() {
        return collectionLogManager;
    }

    public CollectionLogGUI getCollectionLogGUI() {
        return collectionLogGUI;
    }

    public LeaderboardService getLeaderboardService() {
        return leaderboardService;
    }

    public LeaderboardGUI getLeaderboardGUI() {
        return leaderboardGUI;
    }

    public MineMasteryManager getMineMasteryManager() {
        return mineMasteryManager;
    }

    public MineMasteryGUI getMineMasteryGUI() {
        return mineMasteryGUI;
    }

    public DailyContractManager getDailyContractManager() {
        return dailyContractManager;
    }

    public DailyContractGUI getDailyContractGUI() {
        return dailyContractGUI;
    }

    public PetLevelManager getPetLevelManager() {
        return petLevelManager;
    }

    public PetLevelGUI getPetLevelGUI() {
        return petLevelGUI;
    }

    public ArmorSetBonusManager getArmorSetBonusManager() {
        return armorSetBonusManager;
    }

    public PickaxeSpecializationManager getPickaxeSpecializationManager() {
        return pickaxeSpecializationManager;
    }

    public PickaxeSpecializationGUI getPickaxeSpecializationGUI() {
        return pickaxeSpecializationGUI;
    }

    public MiningBonusManager getMiningBonusManager() {
        return miningBonusManager;
    }

    public ZentiumShopManager getZentiumShopManager() {
        return zentiumShopManager;
    }

    public ZentiumShopGUI getZentiumShopGUI() {
        return zentiumShopGUI;
    }

    public RebirthForgeManager getRebirthForgeManager() {
        return rebirthForgeManager;
    }

    public RebirthForgeGUI getRebirthForgeGUI() {
        return rebirthForgeGUI;
    }

    public PlayerStatsService getPlayerStatsService() {
        return playerStatsService;
    }

    public MyStatsGUI getMyStatsGUI() {
        return myStatsGUI;
    }
}