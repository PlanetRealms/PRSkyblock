package gg.mylittleplanet.skyblock;

import com.google.gson.Gson;
import com.infernalsuite.asp.api.AdvancedSlimePaperAPI;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.event.EventSubscription;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.event.bus.SimpleEventBus;
import gg.mylittleplanet.event.registry.EventRegistry;
import gg.mylittleplanet.event.registry.SimpleEventRegistry;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.annotation.reflection.MLPAnnotationsReflection;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.booster.BoosterManager;
import gg.mylittleplanet.skyblock.chat.ChatManager;
import gg.mylittleplanet.skyblock.cmd.CommandForwardsManager;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryManager;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPConfig.MongoDB;
import gg.mylittleplanet.skyblock.config.MLPConfig.RabbitMQ;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomy;
import gg.mylittleplanet.skyblock.gson.GsonHandler;
import gg.mylittleplanet.skyblock.gui.InventoryConfigManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.hologram.LeaderboardHologramManager;
import gg.mylittleplanet.skyblock.message_queue.RabbitManager;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.message_queue.RemoteListener;
import gg.mylittleplanet.skyblock.papi.MLPPlaceholderHook;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfigManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.generator.type.PlanetOreGeneratorTypeManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsConfigManager;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceCodec;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStatsCodec;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingsConfigManager;
import gg.mylittleplanet.skyblock.planet.skills.SkillManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.afk.PlayerAFKManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.skyblock.player.pet.config.PetTypeConfigManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.skyblock.season.GlobalSeasonManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerMessenger;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStartEvent;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStopEvent;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingCodec;
import gg.mylittleplanet.skyblock.shop.config.ShopConfigManager;
import gg.mylittleplanet.skyblock.task.TickBalancedTasks;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.request.TradeRequestManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.skyblock.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.mongo.MongoHandler;
import gg.mylittleplanet.toolkit.mongo.codec.ItemStackCodec;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InitializeStatic;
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
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;

import java.io.IOException;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.stream.Collectors;

// FIXME check if tasks which can be async are async and maybe use the tick balancer
@Getter
public final class MLPSkyblock extends JavaPlugin {
    public static MLPSkyblock INSTANCE;
    private final TaskScheduler taskScheduler = new TaskScheduler();
    private final DataSavingManager dataSavingManager = new DataSavingManager(10, Duration.ofSeconds(1));
    private final Set<CommandAPICommand> commands = new HashSet<>();
    private final Set<Listener> listeners = new HashSet<>();
    private String serverId;
    private Gson gson;
    private MLPSounds sounds;
    private CodecRegistry codecRegistry;
    private Datastore mongoDatastore;
    private MongoLoader slimeLoader;
    private AdvancedSlimePaperAPI slimePaperAPI;
    private HoloEasy holoEasy;

    private final MLPEconomy economy = new MLPEconomy();

    private RabbitManager rabbitManager;
    private EventBus<RemoteEvent> localEventBus;
    private final EventRegistry<RemoteEvent> localEventRegistry = new SimpleEventRegistry<>(RemoteEvent.class);
    private RemoteEventBus remoteEventBus;
    private RemoteListener rabbitListener;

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
    private RemoteServerMessenger remoteServerMessenger;
    private RemotePlanetManager remotePlanetManager;
    private PlayerDeferredMessagesManager playerDeferredMessagesManager;
    private AuctionHouseManager auctionHouseManager;
    private ShopConfigManager shopConfigManager;
    private CommandForwardsManager commandForwardsManager;
    private RemotePlayerManager remotePlayerManager;
    private AuctionHistoryManager auctionHistoryManager;
    private TradeManager tradeManager;
    private TradeRequestManager tradeRequestManager;
    private ChatManager chatManager;
    private BoosterManager boosterManager;
    private InventoryConfigManager inventoryConfigManager;
    private SkillManager skillManager;
    private LeaderboardManager leaderboardManager;
    private LeaderboardHologramManager leaderboardHologramManager;
    private PlayerAFKManager playerAFKManager;
    private GlobalSeasonManager globalSeasonManager;
    private PlanetOreGeneratorTypeManager planetOreGeneratorTypeManager;
    private PetTypeConfigManager petTypeConfigManager;

    @Override
    public void onLoad() {
        INSTANCE = this;
        this.slimePaperAPI = AdvancedSlimePaperAPI.instance();
    }

    @Override
    public void onEnable() {
        this.gson = GsonHandler.withAnnotations().create();

        Bukkit.getServicesManager().register(Economy.class, economy, this, ServicePriority.High);

        this.initializeConfigClasses();
        this.serverId = MLPConfig.SERVER_ID.getValue();
        this.holoEasy = new HoloEasy(this);

        this.initializeSlimeWorldManager();
        this.initializeMongoDatastore();
        this.initializeManagers();

        this.loadData();

        // all in the thenAccept is run asynchronously as well as the initializeMessageQueue
        this.initializeMessageQueue().thenAccept(unused -> {
            this.commands.addAll(MLPAnnotationsReflection.registerCommands(this, this.getClass().getPackageName()));

            this.commandForwardsManager.loadAction(true);

            // automatically puts the bukkit listeners into the listeners set
            // and the remote listeners into the local event registry
            MLPAnnotationsReflection.registerAllListeners(this, this.getClass().getPackageName());

            CustomBlockData.registerListener(this);

            remoteEventBus.post(new RemoteServerStartEvent());
        }).exceptionally(throwable -> {
            ErrorLog.unexpectedError("Failed to initialize message queue", throwable);
            return null;
        });

        // FIXME remove (just for testing)
        new Test();

        new MLPPlaceholderHook().register();

        this.scheduleTasks();

        // FIXME when loading planet on game1 and then directly going to game2 and trying to do /planet go
        //   an exception is thrown

        // FIXME kicks should kick from the whole network, not only one game server
    }

    @Override
    public void onDisable() {
        // FIXME when one server shutsdown it seems like other servers still think it hosts the planet?
        //   because the next time it starts and I do /planet go I still go to there
        Bukkit.getServicesManager().unregister(Economy.class, economy);

        this.saveData();
        this.tradeManager.shutdown();

        remoteEventBus.post(new RemoteServerStopEvent(Bukkit.getOnlinePlayers().stream()
                .map(Entity::getUniqueId)
                .collect(Collectors.toSet())
        ));
        planetManager.getValues().forEach(planetManager::shutdownPlanet);

        try {
            rabbitManager.shutdown();
        } catch (Exception e) {
            this.getLogger().log(Level.SEVERE, "Failed to shutdown RabbitMQ manager", e);
        }

        this.cancelTasks();
    }

    private void initializeConfigClasses() {
        final Reflections reflections = new Reflections(new ConfigurationBuilder()
                .setUrls(ClasspathHelper.forPackage(this.getClass().getPackageName()))
                .setScanners(Scanners.TypesAnnotated));

        final Set<Class<?>> configClasses = reflections.getTypesAnnotatedWith(ConfigPropertyClass.class);
        configClasses.forEach(InitializeStatic::initializeAll);
    }

    private void initializeSlimeWorldManager() {
        this.slimeLoader = new MongoLoader(
                WorldManagerConfig.MongoDB.DATABASE.getValue(),
                WorldManagerConfig.MongoDB.COLLECTION.getValue(),
                WorldManagerConfig.MongoDB.USERNAME.getValue(),
                WorldManagerConfig.MongoDB.PASSWORD.getValue(),
                WorldManagerConfig.MongoDB.AUTH.getValue(),
                WorldManagerConfig.MongoDB.HOST.getValue(),
                WorldManagerConfig.MongoDB.PORT.getValue(),
                WorldManagerConfig.MongoDB.URI.getValue()
        );
    }

    private void initializeMongoDatastore() {
        this.codecRegistry = MongoHandler.getCodecRegistry(codecs -> CodecRegistries.fromCodecs(
                new PlayerPointStatsCodec(),
                new ItemStackCodec(),
                new PlanetPointsSourceCodec<>(),
                new AbstractSettingCodec(codecs)
        ));

        this.mongoDatastore = MongoHandler.initMongoDBAndMorphia(
                MongoDB.URI.getValue(),
                MongoDB.HOST.getValue(),
                MongoDB.PORT.getValue(),
                MongoDB.USERNAME.getValue(),
                MongoDB.PASSWORD.getValue(),
                MongoDB.AUTH.getValue(),
                MongoDB.DATABASE.getValue(),
                codecRegistry
        );
    }

    private void initializeManagers() {
        this.sounds = new MLPSounds(this, dataSavingManager, gson);
        this.playerActionCooldownManager = new PlayerActionCooldownManager();
        this.customActionManager = new CustomActionManager();
        this.planetConfigManager = new PlanetConfigManager(this, dataSavingManager, gson);
        this.planetWorldManager = new PlanetWorldManager(this);
        this.planetSettingsConfigManager = new PlanetSettingsConfigManager(this, dataSavingManager, gson);
        this.planetMemberSettingsConfigManager = new PlanetMemberSettingsConfigManager(this, dataSavingManager, gson);
        this.planetDataManager = new PlanetDataManager(this, mongoDatastore);
        this.planetInvitesManager = new PlanetInvitesManager(this, mongoDatastore);
        this.playerManager = new MLPPlayerManager(this, mongoDatastore);
        this.remotePlayerManager = new RemotePlayerManager();
        this.planetManager = new PlanetManager(this);
        this.remoteServerMessenger = new RemoteServerMessenger(this);
        this.remotePlanetManager = new RemotePlanetManager(remoteServerMessenger);
        this.playerDeferredMessagesManager = new PlayerDeferredMessagesManager(this, mongoDatastore);
        this.auctionHouseManager = new AuctionHouseManager(this, mongoDatastore);
        this.shopConfigManager = new ShopConfigManager(this, dataSavingManager, gson);
        this.commandForwardsManager = new CommandForwardsManager(this, dataSavingManager, gson);
        this.auctionHistoryManager = new AuctionHistoryManager(this, mongoDatastore);
        this.tradeManager = new TradeManager();
        this.tradeRequestManager = new TradeRequestManager();
        this.chatManager = new ChatManager();
        this.boosterManager = new BoosterManager(this, mongoDatastore);
        this.inventoryConfigManager = new InventoryConfigManager(this, dataSavingManager, gson);
        this.skillManager = new SkillManager(this, dataSavingManager, gson);
        this.leaderboardManager = new LeaderboardManager();
        this.leaderboardHologramManager = new LeaderboardHologramManager(this, dataSavingManager, gson);
        this.playerAFKManager = new PlayerAFKManager();
        this.globalSeasonManager = new GlobalSeasonManager(this, mongoDatastore);
        this.planetOreGeneratorTypeManager = new PlanetOreGeneratorTypeManager(this, dataSavingManager, gson);
        this.petTypeConfigManager = new PetTypeConfigManager(this, dataSavingManager, gson);
    }

    private CompletableFuture<Void> initializeMessageQueue() {
        this.rabbitManager = new RabbitManager(
                RabbitMQ.USERNAME.getValue(),
                RabbitMQ.PASSWORD.getValue(),
                RabbitMQ.HOST.getValue(),
                RabbitMQ.PORT.getValue()
        );

        final CompletableFuture<Void> future = new CompletableFuture<>();

        taskScheduler.schedule(Tasks.async(this, ctx -> {
            this.rabbitManager.initializeConnection();

            final EventBus.EventExceptionHandler exceptionHandler = new EventBus.EventExceptionHandler() {
                @Override
                public <E> void eventExceptionCaught(@NotNull EventBus<? super E> eventBus, @NotNull EventSubscription<? super E> eventSubscription, @NotNull E e, @NotNull Throwable throwable) {
                    ErrorLog.unexpectedError("Error dispatching event: " + e, throwable);
                }
            };
            this.localEventBus = new SimpleEventBus<>(localEventRegistry, exceptionHandler);

            this.remoteEventBus = new RemoteEventBus(RabbitMQ.EVENTS_EXCHANGE.getValue(), gson, rabbitManager.getChannel(), serverId);
            this.rabbitListener = new RemoteListener(rabbitManager.getChannel(), gson, localEventBus, serverId);
            try {
                final String queueName = serverId + ".events";
                this.rabbitManager.declareAndBindEphemeralQueue(queueName, RabbitMQ.EVENTS_EXCHANGE.getValue());
                // FIXME will the localEventBus be posting async?? It maybe should? Not 100% sure
                //   but in some listeners we do blocking calls, so async might be nice
                this.rabbitListener.startListening(queueName);
                future.complete(null);
            } catch (IOException e) {
                ErrorLog.unexpectedError("Failed to initialize RabbitMQ listener", e);
                future.completeExceptionally(e);
            }
        }));

        return future;
    }

    public void registerCommand(@NotNull CommandAPICommand command) {
        command.register();
        this.commands.add(command);
    }

    public void registerListener(@NotNull Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, this);
        this.listeners.add(listener);
    }

    @SuppressWarnings("unchecked")
    public <E extends RemoteEvent> void registerRemoteListener(@NotNull Class<?> eventType, @NotNull EventSubscriber<?> subscriber) {
        this.localEventRegistry.subscribe((Class<E>) eventType, (EventSubscriber<E>) subscriber);
    }

    public void unregisterListener(@NotNull Listener listener) {
        this.listeners.remove(listener);
        HandlerList.unregisterAll(listener);
    }

    private void loadData() {
        this.sounds.loadAction(true);
        this.planetWorldManager.loadTemplateWorldsAsync();
        this.auctionHouseManager.loadAction();
        this.shopConfigManager.loadFilesAction();
        this.inventoryConfigManager.loadFilesAction();
        this.skillManager.loadFilesAction();
        this.globalSeasonManager.loadAction();
        this.planetOreGeneratorTypeManager.loadAction(true);
        taskScheduler.schedule(Tasks.async(this, ctx -> {
            this.auctionHouseManager.loadAction();
            this.auctionHistoryManager.loadAction();
            this.planetSettingsConfigManager.loadAction(true);
            this.planetMemberSettingsConfigManager.loadAction(true);
            this.playerManager.loadAllPlayerNames();
            this.playerManager.loadPlayerToPlanetMap();
            this.planetConfigManager.loadAction(true);
            this.boosterManager.loadAction();
            this.leaderboardManager.loadAction();
            this.leaderboardHologramManager.loadAction(false);
            this.petTypeConfigManager.loadFilesAction();
        }));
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
}
