package gg.mylittleplanet.skyblock.world;

import com.infernalsuite.asp.api.AdvancedSlimePaperAPI;
import com.infernalsuite.asp.api.exceptions.CorruptedWorldException;
import com.infernalsuite.asp.api.exceptions.NewerFormatException;
import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.api.exceptions.WorldAlreadyExistsException;
import com.infernalsuite.asp.api.world.SlimeWorld;
import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages player-specific Skyblock worlds (planets) using the Advanced Slime Paper API.
 *
 * <p>This manager handles world creation and loading through a template-based approach:
 * multiple "start world" templates are loaded and one is randomly selected and cloned for new players.
 * After initial creation, player worlds are loaded directly from MongoDB using the player's UUID.</p>
 *
 * <p><b>Usage:</b></p>
 * <ol>
 *   <li>Call {@link #loadStartWorldsAsync()} during plugin initialization</li>
 *   <li>Use {@link #getPlanetWorldAsync(UUID)} to retrieve/create player worlds</li>
 * </ol>
 *
 * <p><b>World Loading Logic:</b></p>
 * <ul>
 *   <li>First time: Clones a random start world template for the player</li>
 *   <li>Subsequent times: Loads the existing world from MongoDB</li>
 * </ul>
 *
 * <p><b>Threading:</b> World operations are performed asynchronously to prevent server lag,
 * with proper synchronization for Bukkit world loading. A latch ensures the start worlds
 * are loaded before any player operations.</p>
 *
 * <p><b>Error Handling:</b> Returns null for failed operations. If the start worlds fail
 * to load, the plugin is disabled.</p>
 */
public class PlanetWorldManager {
    private final @NotNull MLPSkyblock plugin;
    private final @NotNull Logger logger;
    private final @NotNull TaskScheduler taskScheduler;
    private final @NotNull MongoLoader slimeLoader;
    private final @NotNull AdvancedSlimePaperAPI slimePaperAPI;
    @Getter
    private final @NotNull Map<String, SlimeWorld> startWorlds = new HashMap<>();
    private final CountDownLatch startWorldLoadLatch = new CountDownLatch(1);
    private volatile boolean startWorldsLoaded = false;

    public PlanetWorldManager(@NotNull MLPSkyblock plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.taskScheduler = plugin.getTaskScheduler();
        this.slimeLoader = plugin.getSlimeLoader();
        this.slimePaperAPI = plugin.getSlimePaperAPI();
    }

    /**
     * Asynchronously loads the configured start world templates.
     * This method should be called during plugin initialization to ensure
     * that start worlds are available before any player operations.
     */
    public void loadStartWorldsAsync() {
        taskScheduler.schedule(Tasks.async(plugin, ctx -> {
            try {
                final List<String> worldNames = WorldManagerConfig.START_WORLD_NAMES.getValue();

                if (worldNames.isEmpty()) {
                    logger.severe("No start world templates configured!");
                    Bukkit.getPluginManager().disablePlugin(plugin);
                    return;
                }

                int successfullyLoaded = 0;
                for (String worldName : worldNames) {
                    try {
                        SlimeWorld world = slimePaperAPI.readWorld(slimeLoader, worldName, false, new SlimePropertyMap());
                        startWorlds.put(worldName, world);
                        logger.info("Successfully loaded start world: " + worldName);
                        successfullyLoaded++;
                    } catch (CorruptedWorldException | IOException | UnknownWorldException | NewerFormatException e) {
                        logger.log(Level.WARNING, "Failed to load start world '" + worldName + "': " + e.getMessage());
                    }
                }

                if (successfullyLoaded == worldNames.size()) {
                    startWorldsLoaded = true;
                    logger.info("Successfully loaded all start worlds: " + startWorlds.keySet());
                } else {
                    logger.severe("Failed to load any start worlds!");
                    Bukkit.getPluginManager().disablePlugin(plugin);
                }
            } finally {
                startWorldLoadLatch.countDown();
            }
        }));
    }

    /**
     * Asynchronously retrieves or creates a player-specific planet world.
     * If the world is already loaded, it returns it immediately.
     * If not, it loads the world from MongoDB. If the world is not found on the database it will return null.
     *
     * @param uuid The UUID of the player whose planet world is requested
     * @return A CompletableFuture that resolves to the SlimeWorldInstance or null if the world is not found on the database or loading fails.
     */
    public @NotNull CompletableFuture<@Nullable SlimeWorldInstance> getPlanetWorldAsync(@NotNull UUID uuid) {
        if (slimePaperAPI.getLoadedWorld(uuid.toString()) != null) {
            // If the world is already loaded, return it immediately
            return CompletableFuture.completedFuture(slimePaperAPI.getLoadedWorld(uuid.toString()));
        }

        // If the world is not loaded, we need to load it from MongoDB
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Wait until start worlds are loaded
                startWorldLoadLatch.await();

                if (!startWorldsLoaded) {
                    logger.warning("Start worlds failed to load, cannot load player planet: " + uuid);
                    return null;
                }

                try {
                    final SlimeWorld world = slimePaperAPI.readWorld(slimeLoader, uuid.toString(), false, new SlimePropertyMap());
                    // Convert SlimeWorld to Bukkit World and return it
                    final CompletableFuture<SlimeWorldInstance> worldFuture = new CompletableFuture<>();
                    taskScheduler.schedule(Tasks.sync(plugin, ctx ->
                            worldFuture.complete(slimePaperAPI.loadWorld(world, true))
                    ));
                    // FIXME maybe this will be blocking!
                    return worldFuture.join();
                } catch (NewerFormatException | CorruptedWorldException | IOException e) {
                    logger.log(Level.WARNING, "Failed to load player planet: " + e.getMessage(), e);
                    return null;
                } catch (UnknownWorldException e) {
                    return null;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.log(Level.WARNING, "Thread interrupted while waiting for start worlds", e);
                return null;
            }
        }).exceptionally(ex -> {
            logger.log(Level.SEVERE, "Error retrieving planet world for UUID: " + uuid, ex);
            return null;
        });
    }

    public @NotNull CompletableFuture<@Nullable SlimeWorldInstance> createPlanetWorldAsync(@NotNull UUID uuid, @NotNull String templateName) {
        // First do the async work
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (!startWorldsLoaded || startWorlds.isEmpty()) {
                    logger.warning("No start worlds are loaded, cannot create player planet: " + uuid);
                    return null;
                }

                final SlimeWorld selectedTemplate = startWorlds.get(templateName);

                if (selectedTemplate == null) {
                    logger.warning("Selected start world template '" + templateName + "' does not exist.");
                    return null;
                }

                return selectedTemplate.clone(uuid.toString(), slimeLoader);
            } catch (IOException | WorldAlreadyExistsException e) {
                logger.log(Level.SEVERE, "Failed to create planet for player: " + uuid, e);
                return null;
            }
        }).thenCompose(newWorld -> {
            // Then switch to sync for world loading
            if (newWorld == null) {
                return CompletableFuture.completedFuture(null);
            }

            final CompletableFuture<SlimeWorldInstance> future = new CompletableFuture<>();
            taskScheduler.schedule(Tasks.sync(plugin, ctx -> {
                try {
                    final SlimeWorldInstance loadedWorld = slimePaperAPI.loadWorld(newWorld, true);
                    logger.info("Created new planet for player: " + uuid + " using template: " + newWorld.getName());
                    future.complete(loadedWorld);
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Failed to load world for player: " + uuid, e);
                    future.complete(null);
                }
            }));

            return future;
        }).exceptionally(ex -> {
            logger.log(Level.SEVERE, "Error creating planet world for UUID: " + uuid, ex);
            return null;
        });
    }

    /**
     * Asynchronously saves a player's world and optionally unloads it from the server.
     * This method saves the world to MongoDB and can unload it if specified.
     *
     * @param uuid   The UUID of the player whose world is to be saved
     * @param unload Whether to unload the world after saving
     * @return A CompletableFuture that resolves to true if the save was successful, false otherwise
     * @see #saveAllWorldsSync()
     */
    public @NotNull CompletableFuture<@NotNull Boolean> saveWorldAsync(@NotNull UUID uuid, boolean unload) {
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
                        // FIXME this might be blocking!
                        return unloadedWorldFuture.join();
                    } else {
                        logger.info("Saved world for player: " + uuid + " without unloading.");
                        return true;
                    }
                } else return true;
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error saving world for player: " + uuid, e);
                return false;
            }
        }).exceptionally(ex -> {
            logger.log(Level.SEVERE, "Error saving world for UUID: " + uuid, ex);
            return false;
        });
    }

    /**
     * Synchronously saves all player worlds.
     * This method iterates through all loaded worlds and saves them.
     * It is intended to be called when the server is shutting down otherwise it can be done asynchronously.
     *
     * @see #saveWorldAsync(UUID, boolean)
     */
    // FIXME it gets stuck here onDisable
    public void saveAllWorldsSync() {
        // Save all player worlds
        for (SlimeWorldInstance world : slimePaperAPI.getLoadedWorlds()) {
            UUID uuid;
            try {
                uuid = UUID.fromString(world.getName());
            } catch (IllegalArgumentException ignored) {
                // we want to only save player planet worlds, so skip any non-UUID named worlds
                continue;
            }
            try {
                // FIXME this might be blocking!
                this.saveWorldAsync(uuid, false).join();
            } catch (IllegalArgumentException e) {
                logger.severe("Failed to save world sync for player " + uuid + ": " + e.getMessage());
            }
        }
    }
}