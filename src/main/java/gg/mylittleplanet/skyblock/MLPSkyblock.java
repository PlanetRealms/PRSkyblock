package gg.mylittleplanet.skyblock;

import com.google.gson.Gson;
import com.infernalsuite.asp.api.AdvancedSlimePaperAPI;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import dev.morphia.Datastore;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.event.EventSubscription;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.event.bus.SimpleEventBus;
import gg.mylittleplanet.event.impl.rabbitmq.*;
import gg.mylittleplanet.event.registry.EventRegistry;
import gg.mylittleplanet.event.registry.SimpleEventRegistry;
import gg.mylittleplanet.skyblock.annotation.reflection.MLPAnnotationsReflection;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPConfig.RabbitMQ;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.database.MongoHandler;
import gg.mylittleplanet.skyblock.gson.GsonHandler;
import gg.mylittleplanet.skyblock.message_queue.*;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InitializeStatic;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;

import java.io.IOException;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;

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
    private Datastore mongoDatastore;
    private MongoLoader slimeLoader;
    private AdvancedSlimePaperAPI slimePaperAPI;

    private RabbitManager rabbitManager;
    private EventBus<RabbitEvent> localEventBus;
    private final EventRegistry<RabbitEvent> eventRegistry = new SimpleEventRegistry<>(RabbitEvent.class);
    private RabbitEventBus<RabbitEvent> rabbitEventBus;
    private RabbitListener<RabbitEvent> rabbitListener;

    private MLPPlayerManager playerManager;
    private PlanetWorldManager planetWorldManager;
    private PlanetDataManager planetDataManager;
    private PlanetManager planetManager;

    @Override
    public void onLoad() {
        INSTANCE = this;
        this.slimePaperAPI = AdvancedSlimePaperAPI.instance();
    }

    @Override
    public void onEnable() {
        this.gson = GsonHandler.withAnnotations().create();

        this.initializeConfigClasses();
        this.serverId = MLPConfig.SERVER_ID.getValue();

        this.initializeSlimeWorldManager();
        this.mongoDatastore = MongoHandler.initMongoDBAndMorphia();
        this.initializeManagers();

        this.loadData();
        this.initializeMessageQueue();

        // FIXME next work on upgrades/warp/bin/member system
        // FIXME what happens when player dies on the planet?

        this.commands.addAll(MLPAnnotationsReflection.registerCommands(this, this.getClass().getPackageName()));
        this.listeners.addAll(MLPAnnotationsReflection.registerListeners(this, this.getClass().getPackageName()));

        CustomBlockData.registerListener(this);
    }

    @Override
    public void onDisable() {
        this.saveData();

        try {
            rabbitManager.shutdown();
        } catch (Exception e) {
            this.getLogger().log(Level.SEVERE, "Failed to shutdown RabbitMQ manager", e);
        }

        taskScheduler.cancelAllTasks();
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

    private void initializeManagers() {
        this.sounds = new MLPSounds(this, dataSavingManager, gson);
        this.planetWorldManager = new PlanetWorldManager(this);
        this.planetDataManager = new PlanetDataManager(this, mongoDatastore);
        this.playerManager = new MLPPlayerManager(this,  mongoDatastore);
        this.planetManager = new PlanetManager(this);
    }

    private void initializeMessageQueue() {
        this.rabbitManager = new RabbitManager(
                RabbitMQ.USERNAME.getValue(),
                RabbitMQ.PASSWORD.getValue(),
                RabbitMQ.HOST.getValue(),
                RabbitMQ.PORT.getValue()
        );
        taskScheduler.schedule(Tasks.async(this, ctx -> {
            this.rabbitManager.initializeConnection();

            final EventBus.EventExceptionHandler exceptionHandler = new EventBus.EventExceptionHandler() {
                @Override
                public <E> void eventExceptionCaught(@NotNull EventBus<? super E> eventBus, @NotNull EventSubscription<? super E> eventSubscription, @NotNull E e, @NotNull Throwable throwable) {
                    getLogger().log(Level.SEVERE, "Error dispatching event: " + e, throwable);
                }
            };
            this.localEventBus = new SimpleEventBus<>(eventRegistry, exceptionHandler);

            this.rabbitEventBus = new RabbitEventBus<>(RabbitMQ.EVENTS_EXCHANGE.getValue(), gson, rabbitManager.getChannel(), serverId, RabbitEvent.class);
            this.rabbitListener = new RabbitListener<>(rabbitManager.getChannel(), gson, localEventBus, serverId);
            try {
                final String queueName = serverId + ".events";
                this.rabbitManager.declareAndBindEphemeralQueue(queueName, RabbitMQ.EVENTS_EXCHANGE.getValue());
                this.rabbitListener.startListening(queueName);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }));
    }

    public void registerCommand(@NotNull CommandAPICommand command) {
        command.register();
        this.commands.add(command);
    }

    public void registerListener(@NotNull Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, this);
        this.listeners.add(listener);
    }

    // FIXME maybe remove?? Idk if will be used
    public <E extends RabbitEvent> void registerEventSubscriber(@NotNull Class<? extends E> eventType, @NotNull EventSubscriber<E> subscriber) {
        this.eventRegistry.subscribe(eventType, subscriber);
    }

    public void unregisterListener(@NotNull Listener listener) {
        this.listeners.remove(listener);
        HandlerList.unregisterAll(listener);
    }

    private void loadData() {
        this.sounds.loadAction(true);
        this.playerManager.loadAllPlayerNames();
        this.planetWorldManager.loadStartWorldsAsync();
    }

    private void saveData() {
        this.planetWorldManager.saveAllWorldsSync();
        this.planetDataManager.saveAction();
        this.playerManager.saveAction();
    }
}
