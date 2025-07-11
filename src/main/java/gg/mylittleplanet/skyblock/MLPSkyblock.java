package gg.mylittleplanet.skyblock;

import com.google.gson.Gson;
import com.infernalsuite.aswm.api.AdvancedSlimePaperAPI;
import com.infernalsuite.aswm.loaders.mongo.MongoLoader;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.config.MorphiaConfig;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.skyblock.annotation.reflection.MLPAnnotationsReflection;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.database.DatabaseConfig;
import gg.mylittleplanet.skyblock.database.DatabaseConfig.MongoDB;
import gg.mylittleplanet.skyblock.gson.GsonHandler;
import gg.mylittleplanet.skyblock.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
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

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

@Getter
public final class MLPSkyblock extends JavaPlugin {
    public static MLPSkyblock INSTANCE;
    private final TaskScheduler taskScheduler = new TaskScheduler();
    private final DataSavingManager dataSavingManager = new DataSavingManager(10, Duration.ofSeconds(1));
    private final Set<CommandAPICommand> commands = new HashSet<>();
    private final Set<Listener> listeners = new HashSet<>();
    private Gson gson;
    private MLPSounds sounds;
    private Datastore datastore;
    private MongoLoader slimeLoader;
    private final AdvancedSlimePaperAPI slimePaperAPI = AdvancedSlimePaperAPI.instance();
    private PlanetWorldManager planetWorldManager;

    @Override
    public void onLoad() {
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        this.gson = GsonHandler.withAnnotations().create();

        this.initializeConfigClasses();

        this.initializeSlimeWorldManager();
        this.initializeMongoDBAndMorphia();
        this.initializeManagers();

        this.loadData();

        this.commands.addAll(MLPAnnotationsReflection.registerCommands(this, this.getClass().getPackageName()));
        this.listeners.addAll(MLPAnnotationsReflection.registerListeners(this, this.getClass().getPackageName()));

        CustomBlockData.registerListener(this);
    }

    @Override
    public void onDisable() {
        taskScheduler.cancelAllTasks();
    }

    private void initializeConfigClasses() {
        final Reflections reflections = new Reflections(new ConfigurationBuilder()
                .setUrls(ClasspathHelper.forPackage(this.getClass().getPackageName()))
                .setScanners(Scanners.TypesAnnotated));

        final Set<Class<?>> configClasses = reflections.getTypesAnnotatedWith(ConfigPropertyClass.class);
        configClasses.forEach(InitializeStatic::initializeAll);
    }

    private void initializeMongoDBAndMorphia() {
        final String uri = MongoDB.URI.getValue();
        ConnectionString connectionString;
        if (uri != null && !uri.isEmpty()) {
            // Use URI to connect
            connectionString  = new ConnectionString(uri);
        } else {
            // Use individual properties to connect
            final String host = MongoDB.HOST.getValue();
            final int port = MongoDB.PORT.getValue();
            final String username = MongoDB.USERNAME.getValue();
            final String password = MongoDB.PASSWORD.getValue();
            final String authDb = MongoDB.AUTH.getValue();

            final String connectionStr = String.format(
                    "mongodb://%s:%s@%s:%d/?authSource=%s",
                    username, password, host, port, authDb
            );

            connectionString = new ConnectionString(connectionStr);
        }

        final MongoClient mongoClient = MongoClients.create(MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .build());
        final MorphiaConfig morphiaConfig = MorphiaConfig.load(DatabaseConfig.CONFIG_FILE.getAbsolutePath());

        this.datastore = Morphia.createDatastore(mongoClient, morphiaConfig);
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
        this.sounds = new MLPSounds(this, this.dataSavingManager, this.gson);
        this.planetWorldManager = new PlanetWorldManager(this);
    }

    public void registerCommand(@NotNull CommandAPICommand command) {
        command.register();
        this.commands.add(command);
    }

    public void registerListener(@NotNull Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, this);
        this.listeners.add(listener);
    }

    public void unregisterListener(@NotNull Listener listener) {
        this.listeners.remove(listener);
        HandlerList.unregisterAll(listener);
    }

    private void loadData() {
        this.sounds.loadAction(true);
        this.planetWorldManager.loadStartWorldsAsync();
    }
}
