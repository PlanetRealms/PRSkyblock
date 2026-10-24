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
import com.planetrealms.event.EventSubscriber;
import com.planetrealms.event.EventSubscription;
import com.planetrealms.event.bus.EventBus;
import com.planetrealms.event.bus.SimpleEventBus;
import com.planetrealms.event.impl.rabbitmq.*;
import com.planetrealms.event.registry.EventRegistry;
import com.planetrealms.event.registry.SimpleEventRegistry;
import com.planetrealms.glowingentities.GlowingBlocks;
import com.planetrealms.glowingentities.GlowingEntities;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.protocol.logging.AudienceDebugLogger;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.PRProtocolPlatform;
import com.planetrealms.protocol.event.ProtocolEvent;
import com.planetrealms.protocol.event.ProtocolEventBus;
import com.planetrealms.protocol.event.server.UpstreamServerShutdownEvent;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.actions.CustomActionManager;
import com.planetrealms.protocol.annotation.reflection.PRAnnotationsReflection;
import com.planetrealms.skyblock.auction_house.AuctionHouseManager;
import com.planetrealms.skyblock.auction_house.history.AuctionHistoryManager;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.skyblock.booster.item.BoosterItemManager;
import com.planetrealms.skyblock.cmd.CommandForwardsManager;
import com.planetrealms.skyblock.cmd.custom.CustomCommandManager;
import com.planetrealms.skyblock.config.PRConfig.MongoDB;
import com.planetrealms.skyblock.config.PRConfig.RabbitMQ;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.vault.LegacyVaultEconomy;
import com.planetrealms.skyblock.economy.vault.VaultUnlockedEconomy;
import com.planetrealms.skyblock.gson.GsonFactory;
import com.planetrealms.skyblock.gui.GUIConfigManager;
import com.planetrealms.skyblock.item.db.ItemTracker;
import com.planetrealms.skyblock.item.fake.FakeItemStackHandler;
import com.planetrealms.skyblock.kit.config.KitConfigManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardTypeManager;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramManager;
import com.planetrealms.skyblock.loot.custom.CustomLootActionManager;
import com.planetrealms.skyblock.loot.table.LootTableManager;
import com.planetrealms.skyblock.menu.config.MenuConfigManager;
import com.planetrealms.skyblock.meteor.MeteorManager;
import com.planetrealms.skyblock.meteor.type.MeteorTypeManager;
import com.planetrealms.skyblock.papi.PRPlaceholderHook;
import com.planetrealms.skyblock.papi.PRPlayerVariablesPlaceholderHook;
import com.planetrealms.skyblock.papi.PRPlaceholderTransformationsHook;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.advertisement.PlanetAdvertisementManager;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import com.planetrealms.skyblock.planet.config.PlanetConfigManager;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import com.planetrealms.skyblock.planet.generator.type.PlanetOreGeneratorTypeManager;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceCodec;
import com.planetrealms.skyblock.planet.points.source.player.PlayerPointStatsCodec;
import com.planetrealms.skyblock.planet.remote.ForwardPlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingsConfigManager;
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
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.server.remote.event.RemoteServerStartEvent;
import com.planetrealms.skyblock.server.remote.event.RemoteServerStopEvent;
import com.planetrealms.skyblock.setttings.type.AbstractSettingCodec;
import com.planetrealms.skyblock.task.tick.TickBalancedTasks;
import com.planetrealms.skyblock.test.SkyblockTestInfrastructure;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.request.TradeRequestManager;
import com.planetrealms.skyblock.world.WorldManagerConfig;
import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.logger.DebugLoggerFactory;
import com.planetrealms.toolkit.message_queue.RemoteEventBus;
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
    private final DataSavingManager dataSavingManager = new DataSavingManager(10, Duration.ofSeconds(1));
    private Map<Class<? extends ConfigPropertyClass>, ConfigPropertyClass> registeredConfigs;
    private final Set<ExecutableCommand<?, ?>> commands = new HashSet<>();
    private final Set<Listener> listeners = new HashSet<>();
    private final EventRegistry<RabbitEvent> localEventRegistry = new SimpleEventRegistry<>(RabbitEvent.class);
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
    private SkyblockTestInfrastructure skyblockTestInfrastructure;
    // needs to be RabbitEvent and not only RemoteEvent as ProtocolEvent also comes through here!
    private EventBus<RabbitEvent> localEventBus;
    private RemoteEventBus remoteEventBus;
    private ProtocolEventBus proxyEventBus;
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
    private ForwardPlanetManager forwardPlanetManager;
    private FishHookInstanceManager fishHookInstanceManager;
    private ItemTracker itemTracker;
    private ServerStartupManager serverStartupManager;
    private PlayerChatManager playerChatManager;
    private BoosterItemManager boosterItemManager;


    // FIXME MAKE IT POSSIBLE TO MAKE /spawn /nether and /planet go permissable and server type (LOBBY, NETHER, PLANETS) limited!
    //  so for example only a player with certain perm and only on planets can do /planet go

    @Override
    public void onLoad() {
        INSTANCE = this;
        DEBUG_LOGGER = DebugLoggerFactory.create(this.getLogger(), this, DebugLevel.INFO);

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

        CommandAPI.unregister("msg");

        this.loadData();

        PaperUsageCommandTree.INCORRECT_USAGE_MSG = PRMessages.COMMAND_INCORRECT_USAGE.get();
        PaperUsageCommandTree.INCORRECT_USAGE_SOUND = sounds.get("command-incorrect-usage");

        // all in the thenAccept is run asynchronously as well as the initializeMessageQueue
        this.initializeMessageQueue().thenAccept(_ ->
                taskScheduler.schedule(Tasks.sync(this, _ -> {
                    CommandAPI.unregister("gamemode");

                    this.commands.addAll(PRAnnotationsReflection.registerCommands(this.getClassLoader(), this.getClass().getPackageName()));

                    this.commandForwardsManager.loadAction(true);

                    // automatically puts the bukkit listeners into the listeners set
                    // and the remote listeners into the local event registry
                    PRAnnotationsReflection.registerAllListeners(this, this.getClass().getPackageName());

                    CustomBlockData.registerListener(this);

                    this.loadDataAfterMessageQueueIsInitiated();

                    if (Boolean.TRUE.equals(com.planetrealms.skyblock.config.PRConfig.Test.ENABLED.get())) {
                        try {
                            this.skyblockTestInfrastructure = new SkyblockTestInfrastructure(this);
                            this.skyblockTestInfrastructure.initialize();
                        } catch (Exception exception) {
                            throw new IllegalStateException("Could not start the backend test infrastructure", exception);
                        }
                    }

                    final ProtocolServerData remoteServerData = ProtocolServerData.build();
                    remoteEventBus.post(new RemoteServerStartEvent(remoteServerData));
                    this.serverStartupManager.informServerStartup();
                }))
        ).exceptionally(throwable -> {
            DEBUG_LOGGER.error(DebugSourceImpl.RABBITMQ, "Failed to initialize message queue", throwable);
            return null;
        });

        new PRPlaceholderHook().register();
        new PRPlayerVariablesPlaceholderHook().register();
        new PRPlaceholderTransformationsHook().register();

        this.scheduleTasks();

        FakeItemStackHandler.initialize();
    }

    @Override
    public void onDisable() {
        this.tradeManager.shutdown();
        this.planetManager.serverShutdown();
        this.saveData();

        this.playerManager.serverShutdown();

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
        this.planetInvitesManager = new PlanetInvitesManager(mongoDatastore);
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
        this.fishHookInstanceManager = new FishHookInstanceManager();
        this.itemTracker = new ItemTracker(mongoDatastore);
        this.serverStartupManager = new ServerStartupManager();
        this.playerChatManager = new PlayerChatManager();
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

        taskScheduler.schedule(Tasks.async(this, _ -> {
            this.rabbitManager.initializeConnection();

            final EventBus.EventExceptionHandler exceptionHandler = new EventBus.EventExceptionHandler() {
                @Override
                public <E> void eventExceptionCaught(@NotNull EventBus<? super E> eventBus, @NotNull EventSubscription<? super E, ?> eventSubscription, @NotNull E e, @NotNull Throwable throwable) {
                    DEBUG_LOGGER.error(DebugSourceImpl.RABBITMQ, "Error dispatching event: " + e, throwable);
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
                DEBUG_LOGGER.error(DebugSourceImpl.RABBITMQ, "Failed to initialize RabbitMQ listener", e);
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
        this.planetOreGeneratorTypeManager.loadFilesAction();
        this.planetSpawnerTypeManager.loadFilesAction();
        this.glowColorConfigManager.loadFilesAction();
        this.glowAnimationConfigManager.loadFilesAction();
        this.planetConfigManager.loadAction(true);
        this.planetWorldManager.loadTemplateWorldsAsync();
        this.auctionHouseManager.loadAction();
        this.GUIConfigManager.loadFilesAction();
        this.planetSkillManager.loadFilesAction();
        this.globalSeasonManager.loadAction();
        this.momentumBoosterManager.loadAction(true);
        this.kitConfigManager.loadAction(true);
        this.customCommandManager.loadFilesAction();
        this.meteorTypeManager.loadAction(true);
        this.menuConfigManager.loadFilesAction();
        this.seasonInfoManager.loadAction(true);
        this.lootTableManager.loadFilesAction();
        this.customLootActionManager.loadAction(true);
        this.planetAdvertisementBidManager.loadAction();
        this.boosterItemManager.loadAction(true);
        taskScheduler.schedule(Tasks.async(this, _ -> {
            this.auctionHouseManager.loadAction();
            this.auctionHistoryManager.loadAction();
            this.planetSettingsConfigManager.loadAction(true);
            this.planetMemberSettingsConfigManager.loadAction(true);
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
