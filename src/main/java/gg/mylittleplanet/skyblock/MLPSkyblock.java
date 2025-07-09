package gg.mylittleplanet.skyblock;

import com.google.gson.Gson;
import com.infernalsuite.aswm.api.AdvancedSlimePaperAPI;
import com.infernalsuite.aswm.api.exceptions.CorruptedWorldException;
import com.infernalsuite.aswm.api.exceptions.NewerFormatException;
import com.infernalsuite.aswm.api.exceptions.UnknownWorldException;
import com.infernalsuite.aswm.api.world.SlimeWorld;
import com.infernalsuite.aswm.api.world.properties.SlimePropertyMap;
import com.infernalsuite.aswm.loaders.mongo.MongoLoader;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.skyblock.annotation.reflection.MLPAnnotationsReflection;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gson.GsonHandler;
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
    private Gson gson;
    private MLPSounds sounds;
    private MongoLoader slimeLoader;
    private final AdvancedSlimePaperAPI slimePaperAPI = AdvancedSlimePaperAPI.instance();

    @Override
    public void onLoad() {
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        this.gson = GsonHandler.withAnnotations().create();

        this.initializeConfigClasses();

        this.initializeSlimeWorldManager();
        this.initializeManagers();

        this.commands.addAll(MLPAnnotationsReflection.registerCommands(this, this.getClass().getPackageName()));
        this.listeners.addAll(MLPAnnotationsReflection.registerListeners(this, this.getClass().getPackageName()));

        CustomBlockData.registerListener(this);

        // FIXME remove. Just for testing now
        taskScheduler.schedule(Tasks.laterAsync(this, 200L, ctx -> {
            try {
                SlimeWorld world = slimePaperAPI.readWorld(slimeLoader, "world", false, new SlimePropertyMap());
                slimePaperAPI.saveWorld(world);
            } catch (IOException | UnknownWorldException | NewerFormatException | CorruptedWorldException e) {
                this.getLogger().log(Level.SEVERE, "Failed to read or save the world", e);
                throw new RuntimeException(e);
            }
        }));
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
}
