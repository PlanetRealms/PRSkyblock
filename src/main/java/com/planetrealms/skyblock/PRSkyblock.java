package com.planetrealms.skyblock;

import com.google.gson.Gson;
import com.infernalsuite.asp.api.AdvancedSlimePaperAPI;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import com.planetrealms.commandapi.CommandAPI;
import com.planetrealms.commandapi.ExecutableCommand;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.file.FileLoader;
import com.planetrealms.commons.logger.DebugLevel;
import com.planetrealms.commons.mongo.MongoHandler;
import com.planetrealms.customblockdata.CustomBlockData;
import com.planetrealms.event.EventSubscription;
import com.planetrealms.event.bus.EventBus;
import com.planetrealms.event.impl.rabbitmq.*;
import com.planetrealms.glowingentities.GlowingBlocks;
import com.planetrealms.glowingentities.GlowingEntities;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.protocol.logging.AudienceDebugLogger;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.PRProtocolPlatform;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.protocol.communication.server.ServerShutdownNotification;
import com.planetrealms.skyblock.server.remote.communication.ServerStartNotification;
import com.planetrealms.skyblock.server.remote.communication.ServerStopNotification;
import com.planetrealms.protocol.annotation.reflection.PRCommunicationReflection;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.actions.CustomActionManager;
import com.planetrealms.protocol.annotation.reflection.PRAnnotationsReflection;
import com.planetrealms.skyblock.auction_house.AuctionHouseCache;
import com.planetrealms.skyblock.auction_house.history.AuctionHistoryCache;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.skyblock.booster.item.BoosterItemManager;
import com.planetrealms.skyblock.cmd.access.CommandAccessManager;
import com.planetrealms.skyblock.cmd.custom.CustomCommandManager;
import com.planetrealms.skyblock.config.PRConfig.MongoDB;
import com.planetrealms.skyblock.config.PRConfig.RabbitMQ;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.vault.LegacyVaultEconomy;
import com.planetrealms.skyblock.economy.vault.VaultUnlockedEconomy;
import com.planetrealms.skyblock.gson.GsonFactory;
import com.planetrealms.skyblock.crate.CrateOpeningService;
import com.planetrealms.skyblock.crate.config.CrateConfigManager;
import com.planetrealms.skyblock.crate.model.CrateModelManager;
import com.planetrealms.skyblock.gui.GUIConfigManager;
import com.planetrealms.skyblock.item.db.ItemTracker;
import com.planetrealms.skyblock.item.fake.FakeItemStackHandler;
import com.planetrealms.skyblock.kit.config.KitConfigManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardHologramConfigManager;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramManager;
import com.planetrealms.skyblock.loot.custom.CustomLootActionManager;
import com.planetrealms.skyblock.loot.table.LootTableManager;
import com.planetrealms.skyblock.meteor.MeteorManager;
import com.planetrealms.skyblock.meteor.type.MeteorTypeManager;
import com.planetrealms.skyblock.papi.PRCratePlaceholderHook;
import com.planetrealms.skyblock.papi.PRPlaceholderHook;
import com.planetrealms.skyblock.papi.PRPlayerVariablesPlaceholderHook;
import com.planetrealms.skyblock.papi.PRPlaceholderTransformationsHook;
import com.planetrealms.skyblock.papi.PRRegionPlaceholderHook;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.advertisement.PlanetAdvertisementManager;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import com.planetrealms.skyblock.planet.config.PlanetConfigManager;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.tag.PlanetTagService;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.planet.invite.PlanetInviteService;
import com.planetrealms.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import com.planetrealms.skyblock.planet.member.PlanetMemberKickService;
import com.planetrealms.skyblock.planet.member.PlanetMemberSettingService;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceCodec;
import com.planetrealms.skyblock.planet.points.source.player.PlayerPointStatsCodec;
import com.planetrealms.skyblock.planet.remote.ForwardPlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingsConfigManager;
import com.planetrealms.skyblock.planet.settings.PlanetSettingService;
import com.planetrealms.skyblock.planet.region.PlanetRegionUnlockService;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradeService;
import com.planetrealms.skyblock.planet.skills.PlanetSkillManager;
import com.planetrealms.skyblock.planet.spawner.type.PlanetSpawnerTypeManager;
import com.planetrealms.skyblock.planet.world.PlanetWorldManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.glow.PlayerGlowManager;
import com.planetrealms.skyblock.player.glow.config.GlowColorConfigManager;
import com.planetrealms.skyblock.player.glow.config.GlowAnimationConfigManager;
import com.planetrealms.skyblock.player.afk.PlayerAFKManager;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.fishing.FishHookInstanceManager;
import com.planetrealms.skyblock.player.pet.skin.shard.PetSkinShardConfigManager;
import com.planetrealms.skyblock.player.pet.skin.socket.PetSkinSocketConfigManager;
import com.planetrealms.skyblock.server.ServerStartupManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.player.momentum.bag.MomentumBagManager;
import com.planetrealms.skyblock.player.momentum.booster.MomentumBoosterManager;
import com.planetrealms.skyblock.player.pet.config.PetImplConfigManager;
import com.planetrealms.skyblock.player.pet.skin.PetSkinManager;
import com.planetrealms.skyblock.player.pet.skin.tier.PetSkinTierManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerManager;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.skyblock.requirement.template.RequirementTemplateManager;
import com.planetrealms.skyblock.season.GlobalSeasonManager;
import com.planetrealms.skyblock.season.info.SeasonInfoManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.setttings.type.AbstractSettingCodec;
import com.planetrealms.skyblock.task.tick.TickBalancedTasks;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.request.TradeRequestManager;
import com.planetrealms.skyblock.world.WorldManagerConfig;
import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.logger.DebugLoggerFactory;
import com.planetrealms.toolkit.messaging_channel.PluginMessageBroker;
import com.planetrealms.toolkit.messaging_channel.PluginMessagingChannel;
import com.planetrealms.toolkit.mongo.codec.ItemStackCodec;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.holoeasy.HoloEasy;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Getter
public final class PRSkyblock extends JavaPlugin implements PRProtocolPlatform {
    public static PRSkyblock INSTANCE;
    public static AudienceDebugLogger DEBUG_LOGGER;

    private final TaskScheduler taskScheduler = new TaskScheduler();
    private final BackendRequestExecutor backendRequestExecutor = new BackendRequestExecutor(this);
    private final DataSavingManager dataSavingManager = new DataSavingManager(10, Duration.ofSeconds(1));
    private Map<Class<? extends ConfigPropertyClass>, ConfigPropertyClass> registeredConfigs;
    private final Set<ExecutableCommand<?, ?>> commands = new HashSet<>();
    private final Set<Listener> listeners = new HashSet<>();
    private final NumberFormat compactNumberFormat = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);
    private FileLoader fileLoader;
    private String serverId;
    private ProtocolServerType serverType;
    private final GsonFactory gsonFactory = new GsonFactory();
    private Gson gson;
    private PRSounds sounds;
    private CodecRegistry codecRegistry;
    private Datastore mongoDatastore;
    private MongoLoader slimeLoader;
    private AdvancedSlimePaperAPI slimePaperAPI;
    private GlowingEntities glowingEntities;
    private GlowingBlocks glowingBlocks;
    private HoloEasy holoEasy;
    private RabbitManager rabbitManager;
    private BackendCommunicator communicator;
    private String backendCommunicationQueue;
    private String proxyCommunicationQueue;
    private PluginMessageBroker pluginMessageBroker;

    private PlayerActionCooldownManager playerActionCooldownManager;
    private PlanetConfigManager planetConfigManager;
    private CustomActionManager customActionManager;
    private PRPlayerManager playerManager;
    private GlowColorConfigManager glowColorConfigManager;
    private GlowAnimationConfigManager glowAnimationConfigManager;
    private PlayerGlowManager playerGlowManager;
    private PlanetWorldManager planetWorldManager;
    private PlanetSettingsConfigManager planetSettingsConfigManager;
    private PlanetMemberSettingsConfigManager planetMemberSettingsConfigManager;
    private PlanetMemberKickService planetMemberKickService;
    private PlanetMemberSettingService planetMemberSettingService;
    private PlanetSettingService planetSettingService;
    private PlanetRegionUnlockService planetRegionUnlockService;
    private PlanetUpgradeService planetUpgradeService;
    private PlanetDataManager planetDataManager;
    private PlanetTagService planetTagService;
    private PlanetInvitesManager planetInvitesManager;
    private PlanetInviteService planetInviteService;
    private PlanetManager planetManager;
    private PluginMessagingChannel pluginMessagingChannel;
    private RemotePlanetManager remotePlanetManager;
    private PlayerDeferredMessagesManager playerDeferredMessagesManager;
    private AuctionHouseCache auctionHouseManager;
    private CommandAccessManager commandAccessManager;
    private RemotePlayerManager remotePlayerManager;
    private AuctionHistoryCache auctionHistoryManager;
    private TradeManager tradeManager;
    private TradeRequestManager tradeRequestManager;
    private BoosterManager boosterManager;
    private GUIConfigManager GUIConfigManager;
    private PlanetSkillManager planetSkillManager;
    private LeaderboardManager leaderboardManager;
    private LeaderboardHologramManager leaderboardHologramManager;
    private LeaderboardHologramConfigManager leaderboardHologramConfigManager;
    private PlayerAFKManager playerAFKManager;
    private GlobalSeasonManager globalSeasonManager;
    private PetSkinShardConfigManager petSkinShardConfigManager;
    private PetSkinSocketConfigManager petSkinSocketConfigManager;
    private PetImplConfigManager petImplConfigManager;
    private PetSkinTierManager petSkinTierManager;
    private PetSkinManager petSkinManager;
    private PlanetSpawnerTypeManager planetSpawnerTypeManager;
    private MomentumBoosterManager momentumBoosterManager;
    private KitConfigManager kitConfigManager;
    private CrateConfigManager crateConfigManager;
    private CrateModelManager crateModelManager;
    private MomentumBagManager momentumBagManager;
    private PlayerTeleportManager playerTeleportManager;
    private PlayerTPRequestManager playerTPRequestManager;
    private CustomCommandManager customCommandManager;
    private MeteorTypeManager meteorTypeManager;
    private RemoteServerManager remoteServerManager;
    private RequirementTemplateManager requirementTemplateManager;
    private MeteorManager meteorManager;
    private SeasonInfoManager seasonInfoManager;
    private LootTableManager lootTableManager;
    private CustomLootActionManager customLootActionManager;
    private PlanetAdvertisementManager planetAdvertisementManager;
    private PlanetAdvertisementBidManager planetAdvertisementBidManager;
    private ForwardPlanetManager forwardPlanetManager;
    private FishHookInstanceManager fishHookInstanceManager;
    private ItemTracker itemTracker;
    private ServerStartupManager serverStartupManager;
    private PlayerChatManager playerChatManager;
    private BoosterItemManager boosterItemManager;


    @Override
    public void onLoad() {
        INSTANCE = this;
        DEBUG_LOGGER = DebugLoggerFactory.create(this.getLogger(), this, DebugLevel.INFO, PRToolkit.INSTANCE.getLokiLogSink());

        this.slimePaperAPI = AdvancedSlimePaperAPI.instance();
        this.compactNumberFormat.setMaximumFractionDigits(3);
        this.compactNumberFormat.setMinimumFractionDigits(1);
    }

    @Override
    public void onEnable() {
        this.fileLoader = new FileLoader(this.getDataFolder(), this.getClassLoader());
        this.gson = gsonFactory.withAnnotations().create();

        this.registeredConfigs = PRAnnotationsReflection.registerConfigs(this.getClassLoader(), ConfigPropertyClass.class, this.getClass().getPackageName());
        this.serverId = PRToolkit.INSTANCE.getServerId();
        this.serverType = PRToolkit.INSTANCE.getServerType();
        this.glowingEntities = new GlowingEntities(this);
        this.glowingBlocks = new GlowingBlocks(this);
        this.holoEasy = new HoloEasy(this);
        this.pluginMessageBroker = new PluginMessageBroker(this, "BungeeCord", "BungeeCord");

        this.initializeSlimeWorldManager();
        this.initializeMongoDatastore();
        this.initializeManagers();

        new VaultUnlockedEconomy(this).register();
        new LegacyVaultEconomy(this).register();

        DEBUG_LOGGER.setUnexpectedErrorMessage(PRMessages.UNEXPECTED_ERROR.get());
        DEBUG_LOGGER.setUnexpectedErrorSound(INSTANCE.getSounds().get("unexpected-error"));

        this.unregisterVanillaCmds();

        this.loadData();

        PaperUsageCommandTree.INCORRECT_USAGE_MSG = PRMessages.COMMAND_INCORRECT_USAGE.get();
        PaperUsageCommandTree.INCORRECT_USAGE_SOUND = sounds.get("command-incorrect-usage");

        this.initializeMessageQueue().thenAcceptAsync(_ -> {
            final var playerNames = this.playerManager.getPlayerNamesProjectionSync();
            taskScheduler.schedule(Tasks.sync(this, _ -> {
                    this.playerManager.loadAllBasicPlayerData(playerNames);
                    CommandAPI.unregister("gamemode");

                    this.commands.addAll(PRAnnotationsReflection.registerCommands(this.getClassLoader(), this.getClass().getPackageName()));

                    // Local Bukkit listeners and distributed communication handlers use
                    // independent reflection scans. Both finish before RabbitMQ consumes.
                    PRAnnotationsReflection.registerListeners(this, this.getClass().getPackageName());

                    CustomBlockData.registerListener(this);

                    this.loadDataAfterMessageQueueIsInitiated();

                    try {
                        PRCommunicationReflection.registerBackend(
                                this.getClassLoader(),
                                this.getClass().getPackageName(),
                                this.communicator
                        );
                        this.communicator.startListening(this.backendCommunicationQueue, this.proxyCommunicationQueue);
                    } catch (Exception exception) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.RABBITMQ,
                                "Failed to register/start backend communication",
                                exception
                        );
                        Bukkit.getPluginManager().disablePlugin(this);
                        return;
                    }

                    // Publish backend discovery only after the consumer and handlers are ready.
                    this.communicator.broadcast(new ServerStartNotification(ProtocolServerData.build()));
                    this.serverStartupManager.informServerStartup();
                }));
        }).exceptionally(throwable -> {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.RABBITMQ,
                    "Failed to initialize message queue",
                    throwable
            );
            return null;
        });

        this.registerPapiHooks();

        this.scheduleTasks();

        FakeItemStackHandler.initialize();
    }

    @Override
    public void onDisable() {
        CrateOpeningService.finishPendingOpenings();
        this.crateModelManager.removeAll();
        this.tradeManager.shutdown();
        this.planetManager.serverShutdown();
        this.saveData();

        this.playerManager.serverShutdown();

        final Set<UUID> players = Bukkit.getOnlinePlayers().stream()
                .map(Entity::getUniqueId)
                .collect(Collectors.toSet());

        if (this.communicator != null) {
            this.communicator.broadcast(new ServerStopNotification(players));
            this.communicator.notifyProxy(new ServerShutdownNotification(players));
        }

        try {
            rabbitManager.shutdown();
        } catch (Exception e) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.RABBITMQ,
                    "Failed to shutdown RabbitMQ manager",
                    e
            );
        }

        this.cancelTasks();
    }

    private void initializeSlimeWorldManager() {
        this.slimeLoader = new MongoLoader(
                WorldManagerConfig.MongoDB.DATABASE.get(),
                WorldManagerConfig.MongoDB.COLLECTION.get(),
                WorldManagerConfig.MongoDB.USERNAME.get(),
                WorldManagerConfig.MongoDB.PASSWORD.get(),
                WorldManagerConfig.MongoDB.AUTH.get(),
                WorldManagerConfig.MongoDB.HOST.get(),
                WorldManagerConfig.MongoDB.PORT.get(),
                WorldManagerConfig.MongoDB.URI.get()
        );
    }

    private void initializeMongoDatastore() {
        this.codecRegistry = MongoHandler.getCodecRegistry(codecs -> CodecRegistries.fromCodecs(
                new PlayerPointStatsCodec(),
                new ItemStackCodec(),
                new PlanetPointsSourceCodec(),
                new AbstractSettingCodec(codecs)
        ));

        this.mongoDatastore = MongoHandler.initMongoDBAndMorphia(
                MongoDB.URI.get(),
                MongoDB.HOST.get(),
                MongoDB.PORT.get(),
                MongoDB.USERNAME.get(),
                MongoDB.PASSWORD.get(),
                MongoDB.AUTH.get(),
                MongoDB.DATABASE.get(),
                List.of(this.getClass().getPackageName()),
                this.getClassLoader(),
                codecRegistry
        );
    }

    private void initializeManagers() {
        this.sounds = new PRSounds(
                fileLoader,
                new File(this.getDataFolder(), "sounds.json"),
                dataSavingManager,
                gson
        );
        // need to load sounds before initializing the cooldown manager
        // so that's why it's here and not in loadData()
        this.sounds.loadAction(true);
        this.pluginMessagingChannel = new PluginMessagingChannel(this);
        this.remoteServerManager = new RemoteServerManager();
        this.playerActionCooldownManager = new PlayerActionCooldownManager(
                this,
                taskScheduler,
                PRMessages.ACTION_RATE_LIMIT.get(),
                sounds.get("action-rate-limit")
        );
        this.customActionManager = new CustomActionManager();
        this.playerManager = new PRPlayerManager(this, mongoDatastore);
        this.glowColorConfigManager = new GlowColorConfigManager(this, dataSavingManager, gson);
        this.glowAnimationConfigManager = new GlowAnimationConfigManager(this, dataSavingManager, gson);
        this.playerGlowManager = new PlayerGlowManager(this.glowColorConfigManager, this.glowAnimationConfigManager);
        this.planetConfigManager = new PlanetConfigManager(this, dataSavingManager, gson);
        this.planetWorldManager = new PlanetWorldManager(this, this.taskScheduler, this.slimeLoader, this.slimePaperAPI, this.playerManager, this.planetConfigManager);
        this.planetSettingsConfigManager = new PlanetSettingsConfigManager(this, dataSavingManager, gson);
        this.planetMemberSettingsConfigManager = new PlanetMemberSettingsConfigManager(this, dataSavingManager, gson);
        this.planetDataManager = new PlanetDataManager(mongoDatastore);
        this.planetTagService = new PlanetTagService(this);
        this.planetInvitesManager = new PlanetInvitesManager(mongoDatastore);
        this.planetInviteService = new PlanetInviteService(this);
        this.remotePlayerManager = new RemotePlayerManager();
        this.forwardPlanetManager = new ForwardPlanetManager();
        this.planetManager = new PlanetManager(this);
        this.planetSettingService = new PlanetSettingService(this);
        this.planetRegionUnlockService = new PlanetRegionUnlockService(this);
        this.planetUpgradeService = new PlanetUpgradeService(this);
        this.planetMemberSettingService = new PlanetMemberSettingService(this);
        this.remotePlanetManager = new RemotePlanetManager(this);
        this.playerDeferredMessagesManager = new PlayerDeferredMessagesManager(mongoDatastore);
        this.auctionHouseManager = new AuctionHouseCache();
        this.commandAccessManager = new CommandAccessManager(this, dataSavingManager, gson);
        this.auctionHistoryManager = new AuctionHistoryCache();
        this.tradeManager = new TradeManager();
        this.tradeRequestManager = new TradeRequestManager();
        this.boosterManager = new BoosterManager();
        this.GUIConfigManager = new GUIConfigManager(this, dataSavingManager, gson);
        this.planetSkillManager = new PlanetSkillManager(this, dataSavingManager, gson);
        this.leaderboardManager = new LeaderboardManager();
        this.leaderboardHologramConfigManager = new LeaderboardHologramConfigManager(this, dataSavingManager, gson);
        this.leaderboardHologramManager = new LeaderboardHologramManager(this, dataSavingManager, gson);
        this.playerAFKManager = new PlayerAFKManager();
        this.seasonInfoManager = new SeasonInfoManager(this, dataSavingManager, gson);
        this.globalSeasonManager = new GlobalSeasonManager(mongoDatastore);
        this.petSkinShardConfigManager = new PetSkinShardConfigManager(this, dataSavingManager, gson);
        this.petSkinSocketConfigManager = new PetSkinSocketConfigManager(this, dataSavingManager, gson);
        this.petImplConfigManager = new PetImplConfigManager(this, dataSavingManager, gson);
        this.petSkinTierManager = new PetSkinTierManager(this, dataSavingManager, gson);
        this.petSkinManager = new PetSkinManager(this, dataSavingManager, gson);
        this.planetSpawnerTypeManager = new PlanetSpawnerTypeManager(this, dataSavingManager, gson);
        this.momentumBoosterManager = new MomentumBoosterManager(this, dataSavingManager, gson);
        this.kitConfigManager = new KitConfigManager(this, dataSavingManager, gson);
        this.crateConfigManager = new CrateConfigManager(this, dataSavingManager, gson);
        this.crateModelManager = new CrateModelManager();
        this.momentumBagManager = new MomentumBagManager(this, dataSavingManager, gson);
        this.playerTeleportManager = new PlayerTeleportManager(this);
        this.planetMemberKickService = new PlanetMemberKickService(this);
        this.playerTPRequestManager = new PlayerTPRequestManager(this);
        this.customCommandManager = new CustomCommandManager(this, dataSavingManager, gson);
        this.meteorTypeManager = new MeteorTypeManager(this, dataSavingManager, gson);
        this.requirementTemplateManager = new RequirementTemplateManager(this, dataSavingManager, gson);
        this.meteorManager = new MeteorManager();
        this.lootTableManager = new LootTableManager(this, dataSavingManager, gson);
        this.customLootActionManager = new CustomLootActionManager(this, dataSavingManager, gson);
        this.planetAdvertisementManager = new PlanetAdvertisementManager(mongoDatastore);
        this.planetAdvertisementBidManager = new PlanetAdvertisementBidManager(mongoDatastore);
        this.fishHookInstanceManager = new FishHookInstanceManager();
        this.itemTracker = new ItemTracker(mongoDatastore);
        this.serverStartupManager = new ServerStartupManager();
        this.playerChatManager = new PlayerChatManager();
        this.boosterItemManager = new BoosterItemManager(this, dataSavingManager, gson);
    }

    /**
     * Initializes the shared backend/proxy communicator and declares queues, but
     * deliberately does not consume messages yet. Reflection must register the
     * handlers after application managers and data are ready.
     */
    private CompletableFuture<Void> initializeMessageQueue() {
        this.rabbitManager = new RabbitManager(
                RabbitMQ.USERNAME.get(),
                RabbitMQ.PASSWORD.get(),
                RabbitMQ.HOST.get(),
                RabbitMQ.PORT.get(),
                Bukkit::shutdown
        );

        final CompletableFuture<Void> future = new CompletableFuture<>();
        taskScheduler.schedule(Tasks.async(this, _ -> {
            try {
                this.rabbitManager.initializeConnection();

                final EventBus.EventExceptionHandler exceptionHandler = new EventBus.EventExceptionHandler() {
                    @Override
                    public <E> void eventExceptionCaught(
                            @NotNull EventBus<? super E> eventBus,
                            @NotNull EventSubscription<? super E, ?> subscription,
                            @NotNull E event,
                            @NotNull Throwable throwable
                    ) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.RABBITMQ,
                                "Error dispatching communication: " + event,
                                throwable
                        );
                    }
                };

                this.communicator = new BackendCommunicator(
                        RabbitMQ.EVENTS_EXCHANGE.get(),
                        RabbitMQ.PROXY_EVENTS_EXCHANGE.get(),
                        this.gson,
                        this.rabbitManager.createChannel(),
                        this.rabbitManager.createChannel(),
                        this.serverId,
                        exceptionHandler
                );

                final String serverGroup = this.serverType.name().toLowerCase(Locale.ROOT);
                this.backendCommunicationQueue = this.serverId + ".skyblock.events";
                this.proxyCommunicationQueue = this.serverId + ".proxy.events";

                this.registerQueue(
                        this.backendCommunicationQueue,
                        RabbitMQ.EVENTS_EXCHANGE.get(),
                        RabbitMessageBus.BROADCAST_KEY,
                        this.serverId,
                        serverGroup
                );
                this.registerQueue(
                        this.proxyCommunicationQueue,
                        RabbitMQ.PROXY_EVENTS_EXCHANGE.get(),
                        RabbitMessageBus.BROADCAST_KEY,
                        this.serverId,
                        serverGroup
                );

                future.complete(null);
            } catch (Exception exception) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.RABBITMQ,
                        "Failed to initialize backend communication",
                        exception
                );
                future.completeExceptionally(exception);
            }
        }));
        return future;
    }

    private void registerQueue(String queueName, String exchange, String... routingKeys) throws IOException {
        this.rabbitManager.declareAndBindEphemeralQueue(queueName, exchange, 10000L, routingKeys);
    }

    public void registerCommand(@NotNull ExecutableCommand<?, ?> command) {
        command.register();
        this.commands.add(command);
    }

    public void unregisterListener(@NotNull Listener listener) {
        this.listeners.remove(listener);
        HandlerList.unregisterAll(listener);
    }

    private void unregisterVanillaCmds() {
        CommandAPI.unregister("msg");
        CommandAPI.unregister("msg");
        CommandAPI.unregister("tp");
    }

    private void loadData() {
        this.commandAccessManager.loadAction(true);
        this.requirementTemplateManager.loadAction(true);
        this.planetSpawnerTypeManager.loadFilesAction();
        this.glowColorConfigManager.loadFilesAction();
        this.glowAnimationConfigManager.loadFilesAction();
        this.planetConfigManager.loadAction(true);
        this.planetWorldManager.loadTemplateWorldsAsync();
        this.GUIConfigManager.loadFilesAction();
        this.planetSkillManager.loadFilesAction();
        this.globalSeasonManager.loadAction();
        this.momentumBoosterManager.loadAction(true);
        this.kitConfigManager.loadAction(true);
        this.crateConfigManager.loadFilesAction();
        this.customCommandManager.loadFilesAction();
        this.meteorTypeManager.loadAction(true);
        this.seasonInfoManager.loadAction(true);
        this.lootTableManager.loadFilesAction();
        this.customLootActionManager.loadAction(true);
        this.planetAdvertisementBidManager.loadAction();
        this.boosterItemManager.loadAction(true);
        taskScheduler.schedule(Tasks.async(this, _ -> {
            this.planetSettingsConfigManager.loadAction(true);
            this.planetMemberSettingsConfigManager.loadAction(true);
            this.leaderboardHologramConfigManager.loadAction(true);
            this.leaderboardManager.loadAction();
            this.leaderboardHologramManager.loadAction(false);
            this.petSkinShardConfigManager.loadFilesAction();
            this.petSkinSocketConfigManager.loadFilesAction();
            this.petImplConfigManager.loadFilesAction();
            this.petSkinTierManager.loadAction(true);
            this.momentumBagManager.loadAction(true);
            this.petSkinManager.loadFilesAction();
        }));
    }

    private void loadDataAfterMessageQueueIsInitiated() {
        this.playerManager.loadPlayerToPlanetMap();
        // because if other server just now changes the planet tag or something, 
        // we want to be able to receive the change msg on the queue or have db updated before we load this map in.
        this.planetDataManager.loadPlanetIdToTagMap();
        this.planetAdvertisementManager.loadAction();
        this.crateModelManager.respawn();
    }

    private void saveData() {
        this.planetWorldManager.saveAllWorldsSync();
        this.planetDataManager.saveAction();
        this.playerManager.saveAction();
        this.leaderboardHologramManager.saveAction();
    }
    
    private void registerPapiHooks() {
        new PRPlaceholderHook().register();
        new PRCratePlaceholderHook().register();
        new PRPlayerVariablesPlaceholderHook().register();
        new PRPlaceholderTransformationsHook().register();
        new PRRegionPlaceholderHook().register();
    }

    private void scheduleTasks() {
        TickBalancedTasks.scheduleAll();
    }

    private void cancelTasks() {
        taskScheduler.cancelAllTasks();
        TickBalancedTasks.cancelAll();
    }

    @Override
    public void registerListener(@NotNull Object o) {
        if (!(o instanceof Listener listener))
            throw new IllegalArgumentException("Object is not a Bukkit Listener");
        Bukkit.getPluginManager().registerEvents(listener, this);
        this.listeners.add(listener);
    }

}
