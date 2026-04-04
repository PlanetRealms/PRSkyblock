package gg.mylittleplanet.skyblock;

import com.google.gson.Gson;
import com.infernalsuite.asp.api.AdvancedSlimePaperAPI;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import gg.mylittleplanet.commandapi.CommandAPI;
import gg.mylittleplanet.commandapi.ExecutableCommand;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.file.FileLoader;
import gg.mylittleplanet.commons.logger.DebugLevel;
import gg.mylittleplanet.commons.logger.DebugLogger;
import gg.mylittleplanet.commons.mongo.MongoHandler;
import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.event.EventSubscription;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.event.bus.SimpleEventBus;
import gg.mylittleplanet.event.impl.rabbitmq.*;
import gg.mylittleplanet.event.registry.EventRegistry;
import gg.mylittleplanet.event.registry.SimpleEventRegistry;
import gg.mylittleplanet.glowingentities.GlowingBlocks;
import gg.mylittleplanet.glowingentities.GlowingEntities;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.MLPProtocolPlatform;
import gg.mylittleplanet.protocol.event.ProtocolEvent;
import gg.mylittleplanet.protocol.event.ProtocolEventBus;
import gg.mylittleplanet.protocol.event.server.UpstreamServerShutdownEvent;
import gg.mylittleplanet.protocol.server.ProtocolServerData;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.protocol.annotation.reflection.MLPAnnotationsReflection;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryManager;
import gg.mylittleplanet.skyblock.booster.BoosterManager;
import gg.mylittleplanet.skyblock.booster.item.BoosterItemManager;
import gg.mylittleplanet.skyblock.cmd.CommandForwardsManager;
import gg.mylittleplanet.skyblock.cmd.custom.CustomCommandManager;
import gg.mylittleplanet.skyblock.config.MLPConfig.MongoDB;
import gg.mylittleplanet.skyblock.config.MLPConfig.RabbitMQ;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomy;
import gg.mylittleplanet.skyblock.gson.GsonFactory;
import gg.mylittleplanet.skyblock.gui.GUIConfigManager;
import gg.mylittleplanet.skyblock.item.db.ItemTracker;
import gg.mylittleplanet.skyblock.item.db.TrackedItemsDB;
import gg.mylittleplanet.skyblock.item.fake.FakeItemStackHandler;
import gg.mylittleplanet.skyblock.kit.config.KitConfigManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.custom.CustomLeaderboardTypeManager;
import gg.mylittleplanet.skyblock.leaderboard.hologram.LeaderboardHologramManager;
import gg.mylittleplanet.skyblock.loot.custom.CustomLootActionManager;
import gg.mylittleplanet.skyblock.loot.table.LootTableManager;
import gg.mylittleplanet.skyblock.menu.config.MenuConfigManager;
import gg.mylittleplanet.skyblock.meteor.MeteorManager;
import gg.mylittleplanet.skyblock.meteor.type.MeteorTypeManager;
import gg.mylittleplanet.skyblock.papi.MLPPlaceholderHook;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.advertisement.PlanetAdvertisementManager;
import gg.mylittleplanet.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfigManager;
import gg.mylittleplanet.skyblock.planet.config.level.PlanetLevelConfigManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import gg.mylittleplanet.skyblock.planet.ore_generator.type.PlanetOreGeneratorTypeManager;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceCodec;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStatsCodec;
import gg.mylittleplanet.skyblock.planet.remote.ForwardPlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingsConfigManager;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillManager;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerTypeManager;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.afk.PlayerAFKManager;
import gg.mylittleplanet.skyblock.player.chat.PlayerChatManager;
import gg.mylittleplanet.skyblock.player.collision.PlayerCollisionManager;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstanceManager;
import gg.mylittleplanet.skyblock.player.pet.skin.shard.PetSkinShardConfigManager;
import gg.mylittleplanet.skyblock.player.pet.skin.socket.PetSkinSocketConfigManager;
import gg.mylittleplanet.skyblock.player.playtime.PlayerPlaytimeTask;
import gg.mylittleplanet.skyblock.server.ServerStartupManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.skyblock.player.item.held.PlayerHeldItemCheckTask;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBagManager;
import gg.mylittleplanet.skyblock.player.momentum.booster.MomentumBoosterManager;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfigManager;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkinManager;
import gg.mylittleplanet.skyblock.player.pet.skin.tier.PetSkinTierManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.requirement.template.RequirementTemplateManager;
import gg.mylittleplanet.skyblock.season.GlobalSeasonManager;
import gg.mylittleplanet.skyblock.season.info.SeasonInfoManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStartEvent;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStopEvent;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingCodec;
import gg.mylittleplanet.skyblock.task.tick.TickBalancedTasks;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.request.TradeRequestManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.MLPToolkit;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.logger.DebugLoggerFactory;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.messaging_channel.PluginMessageBroker;
import gg.mylittleplanet.toolkit.messaging_channel.PluginMessagingChannel;
import gg.mylittleplanet.toolkit.mongo.codec.ItemStackCodec;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import net.milkbowl.vault2.economy.Economy;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.ServicePriority;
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
public final class MLPSkyblock extends JavaPlugin implements MLPProtocolPlatform {
    public static MLPSkyblock INSTANCE;
    public static DebugLogger DEBUG_LOGGER;

    private final TaskScheduler taskScheduler = new TaskScheduler();
    private final DataSavingManager dataSavingManager = new DataSavingManager(10, Duration.ofSeconds(1));
    private Map<Class<? extends ConfigPropertyClass>, ConfigPropertyClass> registeredConfigs;
    private final Set<ExecutableCommand<?, ?>> commands = new HashSet<>();
    private final Set<Listener> listeners = new HashSet<>();
    private final MLPEconomy economy = new MLPEconomy();
    private final EventRegistry<RabbitEvent> localEventRegistry = new SimpleEventRegistry<>(RabbitEvent.class);
    private final NumberFormat compactNumberFormat = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);
    private FileLoader fileLoader;
    private String serverId;
    private ProtocolServerType serverType;
    private final GsonFactory gsonFactory = new GsonFactory();
    private Gson gson;
    private MLPSounds sounds;
    private CodecRegistry codecRegistry;
    private Datastore mongoDatastore;
    private MongoLoader slimeLoader;
    private AdvancedSlimePaperAPI slimePaperAPI;
    private GlowingEntities glowingEntities;
    private GlowingBlocks glowingBlocks;
    private HoloEasy holoEasy;
    private RabbitManager rabbitManager;
    // needs to be RabbitEvent and not only RemoteEvent as ProtocolEvent also comes through here!
    private EventBus<RabbitEvent> localEventBus;
    private RemoteEventBus remoteEventBus;
    private ProtocolEventBus proxyEventBus;
    private PluginMessageBroker pluginMessageBroker;
    
    private PlayerActionCooldownManager playerActionCooldownManager;
    private PlanetConfigManager planetConfigManager;
    private CustomActionManager customActionManager;
    private MLPPlayerManager playerManager;
    private PlanetWorldManager planetWorldManager;
    private PlanetSettingsConfigManager planetSettingsConfigManager;
    private PlanetMemberSettingsConfigManager planetMemberSettingsConfigManager;
    private PlanetDataManager planetDataManager;
    private PlanetInvitesManager planetInvitesManager;
    private PlanetManager planetManager;
    private PluginMessagingChannel pluginMessagingChannel;
    private RemotePlanetManager remotePlanetManager;
    private PlayerDeferredMessagesManager playerDeferredMessagesManager;
    private AuctionHouseManager auctionHouseManager;
    private CommandForwardsManager commandForwardsManager;
    private RemotePlayerManager remotePlayerManager;
    private AuctionHistoryManager auctionHistoryManager;
    private TradeManager tradeManager;
    private TradeRequestManager tradeRequestManager;
    private BoosterManager boosterManager;
    private GUIConfigManager GUIConfigManager;
    private PlanetSkillManager planetSkillManager;
    private LeaderboardManager leaderboardManager;
    private LeaderboardHologramManager leaderboardHologramManager;
    private PlayerAFKManager playerAFKManager;
    private GlobalSeasonManager globalSeasonManager;
    private PlanetOreGeneratorTypeManager planetOreGeneratorTypeManager;
    private PetSkinShardConfigManager petSkinShardConfigManager;
    private PetSkinSocketConfigManager petSkinSocketConfigManager;
    private PetImplConfigManager petImplConfigManager;
    private PetSkinTierManager petSkinTierManager;
    private PetSkinManager petSkinManager;
    private PlanetSpawnerTypeManager planetSpawnerTypeManager;
    private MomentumBoosterManager momentumBoosterManager;
    private KitConfigManager kitConfigManager;
    private MomentumBagManager momentumBagManager;
    private PlayerTeleportManager playerTeleportManager;
    private PlayerTPRequestManager playerTPRequestManager;
    private CustomCommandManager customCommandManager;
    private MeteorTypeManager meteorTypeManager;
    private RemoteServerManager remoteServerManager;
    private RequirementTemplateManager requirementTemplateManager;
    private MenuConfigManager menuConfigManager;
    private MeteorManager meteorManager;
    private SeasonInfoManager seasonInfoManager;
    private LootTableManager lootTableManager;
    private CustomLootActionManager customLootActionManager;
    private PlanetAdvertisementManager planetAdvertisementManager;
    private PlanetAdvertisementBidManager planetAdvertisementBidManager;
    private CustomLeaderboardTypeManager customLeaderboardTypeManager;
    private PlanetLevelConfigManager planetLevelConfigManager;
    private ForwardPlanetManager forwardPlanetManager;
    private FishHookInstanceManager fishHookInstanceManager;
    private TrackedItemsDB trackedItemsDB;
    private ItemTracker itemTracker;
    private ServerStartupManager serverStartupManager;
    private PlayerChatManager playerChatManager;
    private PlayerCollisionManager playerCollisionManager;
    private BoosterItemManager boosterItemManager;

    @Override
    public void onLoad() {
        INSTANCE = this;
        DEBUG_LOGGER = DebugLoggerFactory.create(this.getLogger(), "MLPSkyblock", DebugLevel.INFO);

        this.slimePaperAPI = AdvancedSlimePaperAPI.instance();
        this.compactNumberFormat.setMaximumFractionDigits(3);
        this.compactNumberFormat.setMinimumFractionDigits(1);
    }

    @Override
    public void onEnable() {
        this.fileLoader = new FileLoader(this.getDataFolder(), this.getClassLoader());
        this.gson = gsonFactory.withAnnotations().create();

        Bukkit.getServicesManager().register(Economy.class, economy, this, ServicePriority.High);

        this.registeredConfigs = MLPAnnotationsReflection.registerConfigs(this.getClassLoader(), ConfigPropertyClass.class, this.getClass().getPackageName());
        this.serverId = MLPToolkit.INSTANCE.getServerId();
        this.serverType = MLPToolkit.INSTANCE.getServerType();
        this.glowingEntities = new GlowingEntities(this);
        this.glowingBlocks = new GlowingBlocks(this);
        this.holoEasy = new HoloEasy(this);
        this.pluginMessageBroker = new PluginMessageBroker(this, "BungeeCord", "BungeeCord");

        this.initializeSlimeWorldManager();
        this.initializeMongoDatastore();
        this.initializeManagers();

        CommandAPI.unregister("msg");

        this.loadData();

        PaperUsageCommandTree.INCORRECT_USAGE_MSG = MLPMessages.COMMAND_INCORRECT_USAGE.get();
        PaperUsageCommandTree.INCORRECT_USAGE_SOUND = sounds.get("command-incorrect-usage");

        // all in the thenAccept is run asynchronously as well as the initializeMessageQueue
        this.initializeMessageQueue().thenAccept(unused ->
                taskScheduler.schedule(Tasks.sync(this, ctx -> {
                    CommandAPI.unregister("gamemode");

                    this.commands.addAll(MLPAnnotationsReflection.registerCommands(this.getClassLoader(), this.getClass().getPackageName()));

                    this.commandForwardsManager.loadAction(true);

                    // automatically puts the bukkit listeners into the listeners set
                    // and the remote listeners into the local event registry
                    MLPAnnotationsReflection.registerAllListeners(this, this.getClass().getPackageName());

                    CustomBlockData.registerListener(this);
                    
                    this.loadDataAfterMessageQueueIsInitiated();

                    final ProtocolServerData remoteServerData = ProtocolServerData.build();
                    remoteEventBus.post(new RemoteServerStartEvent(remoteServerData));
                    this.serverStartupManager.informServerStartup(0);
                }))
        ).exceptionally(throwable -> {
            ErrorLog.unexpectedError(DebugSourceImpl.RABBITMQ, "Failed to initialize message queue", throwable);
            return null;
        });

        new Test();

        new MLPPlaceholderHook().register();

        this.scheduleTasks();

        FakeItemStackHandler.initialize();
    }

    @Override
    public void onDisable() {
        Bukkit.getServicesManager().unregister(Economy.class, economy);

        this.tradeManager.shutdown();
        this.planetManager.serverShutdown();
        this.saveData();

        playerManager.getValues().forEach(player -> {
            if (player.getSpawnedPet() != null)
                player.getSpawnedPet().removeMob();
        });

        final Set<UUID> players = Bukkit.getOnlinePlayers().stream()
                .map(Entity::getUniqueId)
                .collect(Collectors.toSet());

        remoteEventBus.post(new RemoteServerStopEvent(players));
        proxyEventBus.postToUpstream(new UpstreamServerShutdownEvent(players));

        try {
            rabbitManager.shutdown();
        } catch (Exception e) {
            DEBUG_LOGGER.error(DebugSourceImpl.RABBITMQ, "Failed to shutdown RabbitMQ manager", e);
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
        this.sounds = new MLPSounds(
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
                MLPMessages.ACTION_RATE_LIMIT.get(),
                sounds.get("action-rate-limit")
        );
        this.customActionManager = new CustomActionManager();
        this.planetConfigManager = new PlanetConfigManager(this, dataSavingManager, gson);
        this.planetWorldManager = new PlanetWorldManager(this);
        this.planetSettingsConfigManager = new PlanetSettingsConfigManager(this, dataSavingManager, gson);
        this.planetMemberSettingsConfigManager = new PlanetMemberSettingsConfigManager(this, dataSavingManager, gson);
        this.planetDataManager = new PlanetDataManager(mongoDatastore);
        this.planetInvitesManager = new PlanetInvitesManager(mongoDatastore);
        this.playerManager = new MLPPlayerManager(this, mongoDatastore);
        this.remotePlayerManager = new RemotePlayerManager();
        this.forwardPlanetManager = new ForwardPlanetManager();
        this.planetManager = new PlanetManager(this);
        this.remotePlanetManager = new RemotePlanetManager(this);
        this.playerDeferredMessagesManager = new PlayerDeferredMessagesManager(mongoDatastore);
        this.auctionHouseManager = new AuctionHouseManager(mongoDatastore);
        this.commandForwardsManager = new CommandForwardsManager(this, dataSavingManager, gson);
        this.auctionHistoryManager = new AuctionHistoryManager(mongoDatastore);
        this.tradeManager = new TradeManager();
        this.tradeRequestManager = new TradeRequestManager();
        this.boosterManager = new BoosterManager(mongoDatastore);
        this.GUIConfigManager = new GUIConfigManager(this, dataSavingManager, gson);
        this.planetSkillManager = new PlanetSkillManager(this, dataSavingManager, gson);
        this.leaderboardManager = new LeaderboardManager();
        this.leaderboardHologramManager = new LeaderboardHologramManager(this, dataSavingManager, gson);
        this.playerAFKManager = new PlayerAFKManager();
        this.seasonInfoManager = new SeasonInfoManager(this, dataSavingManager, gson);
        this.globalSeasonManager = new GlobalSeasonManager(mongoDatastore);
        this.planetOreGeneratorTypeManager = new PlanetOreGeneratorTypeManager(this, dataSavingManager, gson);
        this.petSkinShardConfigManager = new PetSkinShardConfigManager(this, dataSavingManager, gson);
        this.petSkinSocketConfigManager = new PetSkinSocketConfigManager(this, dataSavingManager, gson);
        this.petImplConfigManager = new PetImplConfigManager(this, dataSavingManager, gson);
        this.petSkinTierManager = new PetSkinTierManager(this, dataSavingManager, gson);
        this.petSkinManager = new PetSkinManager(this, dataSavingManager, gson);
        this.planetSpawnerTypeManager = new PlanetSpawnerTypeManager(this, dataSavingManager, gson);
        this.momentumBoosterManager = new MomentumBoosterManager(this, dataSavingManager, gson);
        this.kitConfigManager = new KitConfigManager(this, dataSavingManager, gson);
        this.momentumBagManager = new MomentumBagManager(this, dataSavingManager, gson);
        this.playerTeleportManager = new PlayerTeleportManager(this);
        this.playerTPRequestManager = new PlayerTPRequestManager(this);
        this.customCommandManager = new CustomCommandManager(this, dataSavingManager, gson);
        this.meteorTypeManager = new MeteorTypeManager(this, dataSavingManager, gson);
        this.requirementTemplateManager = new RequirementTemplateManager(this, dataSavingManager, gson);
        this.menuConfigManager = new MenuConfigManager(this, dataSavingManager, gson);
        this.meteorManager = new MeteorManager();
        this.lootTableManager = new LootTableManager(this, dataSavingManager, gson);
        this.customLootActionManager = new CustomLootActionManager(this, dataSavingManager, gson);
        this.planetAdvertisementManager = new PlanetAdvertisementManager(mongoDatastore);
        this.planetAdvertisementBidManager = new PlanetAdvertisementBidManager(mongoDatastore);
        this.customLeaderboardTypeManager = new CustomLeaderboardTypeManager(this, dataSavingManager, gson);
        this.planetLevelConfigManager = new PlanetLevelConfigManager(this, dataSavingManager, gson);
        this.fishHookInstanceManager = new FishHookInstanceManager();
        this.trackedItemsDB = new TrackedItemsDB(mongoDatastore);
        this.itemTracker = new ItemTracker(trackedItemsDB);
        this.serverStartupManager = new ServerStartupManager();
        this.playerChatManager = new PlayerChatManager();
        this.playerCollisionManager = new PlayerCollisionManager();
        this.boosterItemManager = new BoosterItemManager(this, dataSavingManager, gson);
    }

    private CompletableFuture<Void> initializeMessageQueue() {
        this.rabbitManager = new RabbitManager(
                RabbitMQ.USERNAME.get(),
                RabbitMQ.PASSWORD.get(),
                RabbitMQ.HOST.get(),
                RabbitMQ.PORT.get(),
                Bukkit::shutdown
        );

        final CompletableFuture<Void> future = new CompletableFuture<>();

        taskScheduler.schedule(Tasks.async(this, ctx -> {
            this.rabbitManager.initializeConnection();

            final EventBus.EventExceptionHandler exceptionHandler = new EventBus.EventExceptionHandler() {
                @Override
                public <E> void eventExceptionCaught(@NotNull EventBus<? super E> eventBus, @NotNull EventSubscription<? super E, ?> eventSubscription, @NotNull E e, @NotNull Throwable throwable) {
                    ErrorLog.unexpectedError(DebugSourceImpl.RABBITMQ, "Error dispatching event: " + e, throwable);
                }
            };
            this.localEventBus = new SimpleEventBus<>(localEventRegistry, exceptionHandler);

            try {
                this.remoteEventBus = new RemoteEventBus(
                        this,
                        taskScheduler,
                        DEBUG_LOGGER,
                        RabbitMQ.EVENTS_EXCHANGE.get(),
                        gson,
                        rabbitManager.createChannel(),
                        localEventBus,
                        localEventRegistry,
                        serverId
                );
                this.proxyEventBus = new ProtocolEventBus(
                        RabbitMQ.PROXY_EVENTS_EXCHANGE.get(),
                        gson,
                        rabbitManager.createChannel(),
                        serverId,
                        localEventBus,
                        localEventRegistry
                );

                final String groupName = serverType.name().toLowerCase(); // e.g., "lobby", "proxy", "planets"

                final String skyblockQueue = serverId + ".skyblock.events";
                this.registerQueue(
                        skyblockQueue,
                        RabbitMQ.EVENTS_EXCHANGE.get(),
                        RabbitEventBus.BROADCAST_KEY, serverId, groupName
                );
                this.remoteEventBus.startListening(skyblockQueue);

                final String proxyQueue = serverId + ".proxy.events";
                this.registerQueue(
                        proxyQueue,
                        RabbitMQ.PROXY_EVENTS_EXCHANGE.get(),
                        RabbitEventBus.BROADCAST_KEY, serverId, groupName
                );
                this.proxyEventBus.startListening(proxyQueue);

                future.complete(null);
            } catch (IOException e) {
                ErrorLog.unexpectedError(DebugSourceImpl.RABBITMQ, "Failed to initialize RabbitMQ listener", e);
                future.completeExceptionally(e);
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

    private void loadData() {
        this.requirementTemplateManager.loadAction(true);
        this.planetWorldManager.loadTemplateWorldsAsync();
        this.auctionHouseManager.loadAction();
        this.GUIConfigManager.loadFilesAction();
        this.planetSkillManager.loadFilesAction();
        this.globalSeasonManager.loadAction();
        this.planetOreGeneratorTypeManager.loadAction(true);
        this.planetSpawnerTypeManager.loadAction(true);
        this.momentumBoosterManager.loadAction(true);
        this.kitConfigManager.loadFilesAction();
        this.customCommandManager.loadFilesAction();
        this.meteorTypeManager.loadAction(true);
        this.menuConfigManager.loadFilesAction();
        this.seasonInfoManager.loadAction(true);
        this.lootTableManager.loadFilesAction();
        this.customLootActionManager.loadAction(true);
        this.planetAdvertisementBidManager.loadAction();
        this.planetLevelConfigManager.loadAction(true);
        this.boosterItemManager.loadAction(true);
        taskScheduler.schedule(Tasks.async(this, ctx -> {
            this.auctionHouseManager.loadAction();
            this.auctionHistoryManager.loadAction();
            this.planetSettingsConfigManager.loadAction(true);
            this.planetMemberSettingsConfigManager.loadAction(true);
            this.planetConfigManager.loadAction(true);
            this.boosterManager.loadAction();
            this.customLeaderboardTypeManager.loadAction(true);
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
        this.playerManager.loadAllBasicPlayerData();
        this.playerManager.loadPlayerToPlanetMap();
        // because if other server just now changes the planet tag or something, 
        // we want to be able to receive the change msg on the queue or have db updated before we load this map in.
        this.planetDataManager.loadPlanetIdToTagMap();
        this.planetAdvertisementManager.loadAction();
    }

    private void saveData() {
        this.planetWorldManager.saveAllWorldsSync();
        this.planetDataManager.saveAction();
        this.playerManager.saveAction();
        this.boosterManager.saveAction();
        this.leaderboardHologramManager.saveAction();
    }

    private void scheduleTasks() {
        TickBalancedTasks.scheduleAll();
        taskScheduler.schedule(new PlayerHeldItemCheckTask(this));
        taskScheduler.schedule(new PlayerPlaytimeTask(this));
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

    @Override
    public <E extends ProtocolEvent, R> void registerRemoteListener(@NotNull Class<E> eventType, @NotNull EventSubscriber<E, R> subscriber) {
        this.localEventRegistry.subscribe(eventType, subscriber);
    }
}
