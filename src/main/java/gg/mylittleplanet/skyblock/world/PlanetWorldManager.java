package gg.mylittleplanet.skyblock.world;

import com.infernalsuite.aswm.api.AdvancedSlimePaperAPI;
import com.infernalsuite.aswm.api.exceptions.CorruptedWorldException;
import com.infernalsuite.aswm.api.exceptions.NewerFormatException;
import com.infernalsuite.aswm.api.exceptions.UnknownWorldException;
import com.infernalsuite.aswm.api.exceptions.WorldAlreadyExistsException;
import com.infernalsuite.aswm.api.world.SlimeWorld;
import com.infernalsuite.aswm.api.world.properties.SlimePropertyMap;
import com.infernalsuite.aswm.loaders.mongo.MongoLoader;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages player-specific Skyblock worlds (planets) using the Advanced Slime Paper API.
 *
 * <p>This manager handles world creation and loading through a template-based approach:
 * a "start world" template is loaded once and cloned for new players. After initial creation,
 * player worlds are loaded directly from MongoDB using the player's UUID.</p>
 *
 * <p><b>Usage:</b></p>
 * <ol>
 *   <li>Call {@link #loadStartWorldAsync()} during plugin initialization</li>
 *   <li>Use {@link #getPlayerPlanetWorld(UUID)} to retrieve/create player worlds</li>
 * </ol>
 *
 * <p><b>World Loading Logic:</b></p>
 * <ul>
 *   <li>First time: Clones the start world template for the player</li>
 *   <li>Subsequent times: Loads the existing world from MongoDB</li>
 * </ul>
 *
 * <p><b>Threading:</b> World operations are performed asynchronously to prevent server lag,
 * with proper synchronization for Bukkit world loading. A latch ensures the start world
 * is loaded before any player operations.</p>
 *
 * <p><b>Error Handling:</b> Returns null for failed operations. If the start world fails
 * to load, the plugin is disabled.</p>
 */
public class PlanetWorldManager {
    private final @NotNull MLPSkyblock plugin;
    private final @NotNull Logger logger;
    private final @NotNull TaskScheduler taskScheduler;
    private final @NotNull MongoLoader slimeLoader;
    private final @NotNull AdvancedSlimePaperAPI slimePaperAPI;
    private SlimeWorld startWorld;
    private final CountDownLatch startWorldLoadLatch = new CountDownLatch(1);
    private volatile boolean startWorldLoaded = false;

    public PlanetWorldManager(@NotNull MLPSkyblock plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.taskScheduler = plugin.getTaskScheduler();
        this.slimeLoader = plugin.getSlimeLoader();
        this.slimePaperAPI = plugin.getSlimePaperAPI();
    }

    public void loadStartWorldAsync() {
        taskScheduler.schedule(Tasks.async(plugin, ctx -> {
            final String worldName = WorldManagerConfig.START_WORLD_NAME.getValue();
            try {
                this.startWorld = slimePaperAPI.readWorld(slimeLoader, worldName, false, new SlimePropertyMap());
                logger.info("Successfully loaded start world: " + worldName);
                startWorldLoaded = true;
            } catch (IOException | CorruptedWorldException | NewerFormatException | UnknownWorldException e) {
                logger.log(Level.SEVERE, "Failed to load start world: " + e.getMessage());
                Bukkit.getPluginManager().disablePlugin(plugin);
            } finally {
                startWorldLoadLatch.countDown();
            }
        }));
    }

    public @NotNull CompletableFuture<@Nullable World> getPlayerPlanetWorld(@NotNull UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Wait until start world is loaded
                startWorldLoadLatch.await();

                if (!startWorldLoaded) {
                    logger.warning("Start world failed to load, cannot load player planet: " + uuid);
                    return null;
                }

                System.out.println("PROPERTY MAP: " + new SlimePropertyMap().getProperties());
                try {
                    final SlimeWorld world = slimePaperAPI.readWorld(slimeLoader, uuid.toString(), false, new SlimePropertyMap());
                    // Convert SlimeWorld to Bukkit World and return it
                    final CompletableFuture<World> worldFuture = new CompletableFuture<>();
                    taskScheduler.schedule(Tasks.sync(plugin, ctx -> {
                        final SlimeWorld loadedWorld = slimePaperAPI.loadWorld(world, true);
                        worldFuture.complete(Bukkit.getWorld(loadedWorld.getName()));
                    }));
                    return worldFuture.join();
                } catch (UnknownWorldException e) {
                    logger.info("Player planet not found, creating new planet for player: " + uuid);
                    final World newWorld = this.createStartWorldForPlayer(uuid).join();
                    if (newWorld != null) {
                        return newWorld;
                    } else {
                        logger.warning("Failed to create new planet for player: " + uuid);
                        return null;
                    }
                } catch (NewerFormatException | CorruptedWorldException | IOException e) {
                    logger.log(Level.WARNING, "Failed to load player planet: " + e.getMessage(), e);
                    return null;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.log(Level.WARNING, "Thread interrupted while waiting for start world", e);
                return null;
            }
        });
    }

    private @NotNull CompletableFuture<@Nullable World> createStartWorldForPlayer(@NotNull UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (!startWorldLoaded) {
                    logger.warning("Start world is not loaded, cannot create player planet: " + uuid);
                    return null;
                }

                // Create a new world for the player based on the start world
                final SlimeWorld newWorld = startWorld.clone(uuid.toString(), slimeLoader);
                final CompletableFuture<World> worldFuture = new CompletableFuture<>();
                taskScheduler.schedule(Tasks.sync(plugin, ctx -> {
                    final SlimeWorld loadedWorld = slimePaperAPI.loadWorld(newWorld, true);

                    logger.info("Created new planet for player: " + uuid);
                    worldFuture.complete(Bukkit.getWorld(loadedWorld.getName()));
                }));
                return worldFuture.join();
            } catch (IOException | WorldAlreadyExistsException e) {
                logger.log(Level.SEVERE, "Failed to create planet for player: " + uuid, e);
                return null;
            }
        });
    }

    public @NotNull CompletableFuture<@NotNull Boolean> saveWorldForPlayer(@NotNull UUID uuid, boolean unload) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                final String worldName = uuid.toString();
                final SlimeWorld slimeWorld = slimePaperAPI.getLoadedWorld(worldName);
                if (slimeWorld != null) {
                    slimePaperAPI.saveWorld(slimeWorld);
                    if (unload) {
                        final CompletableFuture<Boolean> unloadedWorldFuture = new CompletableFuture<>();
                        taskScheduler.schedule(Tasks.sync(plugin, ctx ->
                                unloadedWorldFuture.complete(Bukkit.unloadWorld(worldName, false))
                        ));
                        logger.info("Saved world for player: " + uuid);
                        return unloadedWorldFuture.join();
                    } else {
                        logger.info("Saved world for player: " + uuid + " without unloading.");
                        return true;
                    }
                } else {
                    logger.warning("World for player " + uuid + " does not exist, cannot save.");
                    return false;
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error saving world for player: " + uuid, e);
                return false;
            }
        });
    }

    public void unLoadWorldForPlayer(@NotNull UUID uuid) {
        taskScheduler.schedule(Tasks.async(plugin, ctx -> {
            try {
                final String worldName = uuid.toString();
                if (Bukkit.getWorld(worldName) != null) {
                    Bukkit.unloadWorld(worldName, false);
                    logger.info("Unloaded world for player: " + uuid);
                } else {
                    logger.warning("World for player " + uuid + " does not exist, cannot unload.");
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error unloading world for player: " + uuid, e);
            }
        }));
    }
}