package com.planetrealms.skyblock.planet.world;

import com.infernalsuite.asp.api.AdvancedSlimePaperAPI;
import com.infernalsuite.asp.api.exceptions.CorruptedWorldException;
import com.infernalsuite.asp.api.exceptions.NewerFormatException;
import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.api.exceptions.WorldAlreadyExistsException;
import com.infernalsuite.asp.api.world.SlimeWorld;
import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.world.WorldManagerConfig;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.function.Supplier;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Manages player-specific Skyblock worlds (planets) using the Advanced Slime Paper API.
 *
 * <p>This manager handles world creation and loading through a template-based approach:
 * multiple "start world" templates are loaded and one is randomly selected and cloned for new players.
 * After initial creation, player worlds are loaded directly from MongoDB using the player's UUID.</p>
 *
 * <p><b>Usage:</b></p>
 * <ol>
 *   <li>Call {@link #loadTemplateWorldsAsync()} during plugin initialization</li>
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
@RequiredArgsConstructor
public class PlanetWorldManager {
    public static final String WORLD_PREFIX = "planet_";

    private final @NotNull PRSkyblock plugin;
    private final @NotNull TaskScheduler taskScheduler;
    private final @NotNull MongoLoader slimeLoader;
    private final @NotNull AdvancedSlimePaperAPI slimePaperAPI;
    private final @NotNull PRPlayerManager playerManager;
    
    @Getter
    private final @NotNull Map<String, SlimeWorld> templateWorlds = new HashMap<>();
    private final CountDownLatch templateWorldLoadLatch = new CountDownLatch(1);
    private volatile boolean templateWorldsLoaded = false;
    // These are actual unfinished loads, not a second copy of the purge state.
    private final Map<UUID, Set<CompletableFuture<?>>> activeWorldLoads = new HashMap<>();

    /**
     * Register each read/clone before it starts so purge can await its completion.
     * The post-registration check closes the race with purge starting simultaneously.
     */
    private @NotNull CompletableFuture<@Nullable SlimeWorldInstance> trackWorldLoad(
            @NotNull UUID planetId,
            @NotNull Supplier<CompletableFuture<@Nullable SlimeWorldInstance>> operation
    ) {
        final CompletableFuture<SlimeWorldInstance> result = new CompletableFuture<>();
        final CompletableFuture<SlimeWorldInstance> tracked = result.whenComplete((world, error) -> {
            synchronized (activeWorldLoads) {
                final Set<CompletableFuture<?>> loads = activeWorldLoads.get(planetId);
                if (loads != null) {
                    loads.remove(result);
                    if (loads.isEmpty())
                        activeWorldLoads.remove(planetId);
                }
            }
        });

        synchronized (activeWorldLoads) {
            activeWorldLoads.computeIfAbsent(planetId, ignored -> new HashSet<>()).add(result);
            if (plugin.getPlanetManager().isPlanetBeingPurged(planetId)) {
                result.complete(null);
                return tracked;
            }
        }

        try {
            operation.get().whenComplete((world, error) -> {
                if (error != null)
                    result.completeExceptionally(error);
                else
                    result.complete(world);
            });
        } catch (Exception ex) {
            result.completeExceptionally(ex);
        }
        return tracked;
    }

    /**
     * Wait for reads and clones that began before purge. Failures of those loads
     * do not prevent cleanup; they must only finish before world deletion.
     */
    public @NotNull CompletableFuture<Void> awaitPendingWorldLoadsAsync(@NotNull UUID planetId) {
        synchronized (activeWorldLoads) {
            final Set<CompletableFuture<?>> loads = activeWorldLoads.get(planetId);
            if (loads == null || loads.isEmpty())
                return CompletableFuture.completedFuture(null);

            return CompletableFuture.allOf(loads.toArray(new CompletableFuture<?>[0]))
                    .handle((ignored, error) -> null);
        }
    }

    /**
     * Asynchronously loads the configured start world templates.
     * This method should be called during plugin initialization to ensure
     * that start worlds are available before any player operations.
     */
    public void loadTemplateWorldsAsync() {
        taskScheduler.schedule(Tasks.async(plugin, ctx -> {
            try {
                final List<String> worldNames = WorldManagerConfig.TEMPLATE_WORLD_NAMES.get();

                if (worldNames.isEmpty()) {
                    DEBUG_LOGGER.error(DebugSourceImpl.CONFIG, "No start world templates configured!");
                    Bukkit.shutdown();
                    return;
                }

                int successfullyLoaded = 0;
                for (String worldName : worldNames) {
                    try {
                        SlimeWorld world = slimePaperAPI.readWorld(slimeLoader, worldName, true, new SlimePropertyMap());
                        templateWorlds.put(worldName, world);
                        DEBUG_LOGGER.info(DebugSourceImpl.CONFIG, "Successfully loaded start world template: " + worldName);
                        successfullyLoaded++;
                    } catch (CorruptedWorldException | IOException | UnknownWorldException | NewerFormatException e) {
                        DEBUG_LOGGER.error(DebugSourceImpl.CONFIG, "Failed to load start world template '" + worldName + "': " + e.getMessage());
                    }
                }

                if (successfullyLoaded == worldNames.size()) {
                    templateWorldsLoaded = true;
                    DEBUG_LOGGER.info(DebugSourceImpl.CONFIG, "Successfully loaded all start worlds templates: " + templateWorlds.keySet());
                } else {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.CONFIG,
                            "Failed to load any start world templates, disabling plugin. " +
                                    "YOU CAN IGNORE ANY ERRORS AFTER THIS POINT AS THEY MIGHT NOT BE RELEVANT. " +
                                    "First solve this issue."
                    );
                    Bukkit.shutdown();
                }
            } finally {
                templateWorldLoadLatch.countDown();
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
        return this.trackWorldLoad(uuid, () -> this.loadPlanetWorldAsync(uuid));
    }

    private @NotNull CompletableFuture<@Nullable SlimeWorldInstance> loadPlanetWorldAsync(@NotNull UUID uuid) {
        final String worldName = WORLD_PREFIX + uuid;
        if (slimePaperAPI.getLoadedWorld(worldName) != null)
            // If the world is already loaded, return it immediately
            return CompletableFuture.completedFuture(slimePaperAPI.getLoadedWorld(worldName));

        // If the world is not loaded, we need to load it from MongoDB
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Wait until start worlds are loaded
                templateWorldLoadLatch.await();

                if (!templateWorldsLoaded) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Start worlds templates failed to load, cannot load player planet: " + uuid
                    );
                    return null;
                }

                try {
                    return slimePaperAPI.readWorld(slimeLoader, worldName, false, new SlimePropertyMap());
                } catch (NewerFormatException | CorruptedWorldException | IOException e) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to load player planet: " + e.getMessage(), e);
                    return null;
                } catch (UnknownWorldException e) {
                    return null;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Thread interrupted while waiting for start worlds templates", e);
                return null;
            }
        }).thenCompose(world -> {
            // If reading the world failed, return null
            if (world == null) return CompletableFuture.completedFuture(null);

            // Now we need to load it on the main thread
            final CompletableFuture<SlimeWorldInstance> worldFuture = new CompletableFuture<>();

            taskScheduler.schedule(Tasks.sync(plugin, ctx -> {
                try {
                    if (plugin.getPlanetManager().isPlanetBeingPurged(uuid)) {
                        worldFuture.complete(null);
                        return;
                    }
                    final SlimeWorldInstance loadedWorld = slimePaperAPI.loadWorld(world, true);
                    worldFuture.complete(loadedWorld);
                } catch (Exception e) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to load world on main thread for UUID: " + uuid, e);
                    worldFuture.complete(null);
                }
            }));

            return worldFuture;
        }).exceptionally(ex -> {
            DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Error retrieving planet world for UUID: " + uuid, ex);
            return null;
        });
    }

    /**
     * Asynchronously creates a new planet world for a player using a specified template.
     * This method clones a start world template and loads it as the player's world.
     *
     * @param uuid         The UUID of the player for whom the planet world is created
     * @param templateName The name of the start world template to use
     * @return A CompletableFuture that resolves to the SlimeWorldInstance or null if creation fails
     */
    public @NotNull CompletableFuture<@Nullable SlimeWorldInstance> createPlanetWorldAsync(@NotNull UUID uuid, @NotNull String templateName) {
        return this.trackWorldLoad(uuid, () -> this.clonePlanetWorldAsync(uuid, templateName));
    }

    private @NotNull CompletableFuture<@Nullable SlimeWorldInstance> clonePlanetWorldAsync(@NotNull UUID uuid, @NotNull String templateName) {
        // First do the async work
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (plugin.getPlanetManager().isPlanetBeingPurged(uuid))
                    return null;

                if (!templateWorldsLoaded || templateWorlds.isEmpty()) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE,"No start worlds templates are loaded, cannot create player planet: " + uuid);
                    return null;
                }

                final SlimeWorld selectedTemplate = templateWorlds.get(templateName);

                if (selectedTemplate == null) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, uuid, "Selected start world template '" + templateName + "' does not exist.");
                    return null;
                }

                return selectedTemplate.clone(WORLD_PREFIX + uuid, slimeLoader);
            } catch (IOException | WorldAlreadyExistsException e) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, uuid,"Failed to create player planet: " + uuid, e);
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
                    if (plugin.getPlanetManager().isPlanetBeingPurged(uuid)) {
                        future.complete(null);
                        return;
                    }
                    final SlimeWorldInstance loadedWorld = slimePaperAPI.loadWorld(newWorld, true);
                    DEBUG_LOGGER.info(DebugSourceImpl.PLANET_INSTANCE,"Created new planet for player: " + uuid + " using template: " + newWorld.getName());
                    future.complete(loadedWorld);
                } catch (Exception e) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to create new planet for player: " + uuid, e);
                    future.complete(null);
                }
            }));

            return future;
        }).exceptionally(ex -> {
            DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Error creating planet world for UUID: " + uuid, ex);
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
        final String worldName = WORLD_PREFIX + uuid;
        return CompletableFuture.supplyAsync(() -> {
            try {
                final SlimeWorld slimeWorld = slimePaperAPI.getLoadedWorld(worldName);

                if (slimeWorld != null) {
                    slimePaperAPI.saveWorld(slimeWorld);
                    return slimeWorld; // Return the world for the next stage
                } else return null; // No world to save
            } catch (Exception e) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to save player planet: " + uuid, e);
                throw new RuntimeException(e); // Let exceptionally handle this
            }
        }).thenCompose(slimeWorld -> {
            if (slimeWorld == null)
                // No world was loaded, so nothing to unload
                return CompletableFuture.completedFuture(true);

            if (!unload) {
                // Save completed successfully, no unload needed
                DEBUG_LOGGER.info(DebugSourceImpl.PLANET_INSTANCE,"Saved world for player: " + uuid + " without unloading.");
                return CompletableFuture.completedFuture(true);
            }

            // Need to unload the world on the main thread
            final CompletableFuture<Boolean> unloadFuture = new CompletableFuture<>();

            taskScheduler.schedule(Tasks.sync(plugin, ctx -> {
                try {
                    boolean unloaded = Bukkit.unloadWorld(worldName, false);
                    DEBUG_LOGGER.info(DebugSourceImpl.PLANET_INSTANCE,"Saved and " + (unloaded ? "unloaded" : "failed to unload") + " world for player: " + uuid);
                    unloadFuture.complete(unloaded);
                } catch (Exception e) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to unload world for player: " + uuid, e);
                    unloadFuture.complete(false);
                } 
            }));

            return unloadFuture;
        }).exceptionally(ex -> {
            DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Error saving world for player: " + uuid, ex);
            return false;
        });
    }

    /**
     * Unloads a planet world on the main thread, waiting for players to transfer
     * out if necessary, then deletes its persisted Slime world asynchronously.
     * The caller must shut down the planet instance before invoking this method.
     *
     * @return true when the world is gone (including an already missing world)
     */
    public @NotNull CompletableFuture<Boolean> deletePlanetWorldAsync(@NotNull UUID planetId) {
        final CompletableFuture<Boolean> worldUnloaded = new CompletableFuture<>();
        taskScheduler.schedule(Tasks.sync(plugin, ctx ->
                this.attemptPurgeWorldUnload(planetId, worldUnloaded, 0)
        ));

        return worldUnloaded.thenCompose(unloaded -> {
            if (!unloaded)
                return CompletableFuture.completedFuture(false);

            return CompletableFuture.supplyAsync(() -> {
                try {
                    slimeLoader.deleteWorld(WORLD_PREFIX + planetId);
                    return true;
                } catch (UnknownWorldException ignored) {
                    // A missing world is valid when retrying a partially completed purge.
                    return true;
                } catch (IOException ex) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to delete world for planet " + planetId, ex);
                    return false;
                }
            });
        });
    }

    /**
     * Bukkit worlds must be unloaded on the main thread. Give pending player
     * transfers up to ten additional seconds before reporting failure.
     */
    private void attemptPurgeWorldUnload(
            @NotNull UUID planetId,
            @NotNull CompletableFuture<Boolean> result,
            int attempts
    ) {
        try {
            final String worldName = WORLD_PREFIX + planetId;
            final var world = Bukkit.getWorld(worldName);
            if (world == null || Bukkit.unloadWorld(world, false)) {
                result.complete(true);
                return;
            }

            if (attempts >= 10) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Cannot unload planet world " + worldName + " for purge");
                result.complete(false);
                return;
            }

            taskScheduler.schedule(Tasks.later(plugin, 20L, ctx ->
                    this.attemptPurgeWorldUnload(planetId, result, attempts + 1)
            ));
        } catch (Exception ex) {
            DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to unload planet world for purge: " + planetId, ex);
            result.complete(false);
        }
    }

    /**
     * Synchronously saves all player worlds.
     * This method iterates through all loaded worlds and saves them.
     * It is intended to be called when the server is shutting down otherwise it can be done asynchronously.
     *
     * @see #saveWorldAsync(UUID, boolean)
     */
    public void saveAllWorldsSync() {
        // During shutdown, we should save synchronously without using async operations
        for (SlimeWorldInstance world : slimePaperAPI.getLoadedWorlds()) {
            final String worldName = world.getName();
            if (!this.isPlanetWorld(worldName)) continue;

            try {
                // Direct synchronous save - no async, no task scheduling
                final SlimeWorld slimeWorld = slimePaperAPI.getLoadedWorld(world.getName());

                if (slimeWorld != null) {
                    slimePaperAPI.saveWorld(slimeWorld);
                    DEBUG_LOGGER.info(DebugSourceImpl.PLANET_INSTANCE,"Saved planet world: " + worldName);
                }
            } catch (Exception e) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to save player planet world: " + worldName, e);
            }
        }
    }

    /**
     * Checks if the given world name corresponds to a planet world.
     * This is done by checking if the world name is a valid UUID.
     *
     * @param worldName the name of the world to check
     * @return true if the world name is a valid UUID, false otherwise
     */
    public boolean isPlanetWorld(@NotNull String worldName) {
        return worldName.startsWith("planet_");
    }

    public boolean isPlanetWorld(@NotNull UUID planetId, @NotNull String worldName) {
        return worldName.equals(WORLD_PREFIX + planetId);
    }

    /**
     * Checks if the given world name corresponds to the planet world of the specified player.
     *
     * @param uuid      the UUID of the player
     * @param worldName the name of the world to check against the player's planet world
     * @return true if the world name matches the player's planet world, false otherwise
     */
    public boolean isPlanetWorldOfPlayer(@NotNull UUID uuid, @NotNull String worldName) {
        final UUID planetId = playerManager.getPlanetIdForPlayer(uuid);
        final UUID worldPlanetId = this.getPlanetOwnerId(worldName);
        return planetId.equals(worldPlanetId);
    }

    public @Nullable UUID getPlanetOwnerId(@NotNull String worldName) {
        if (!this.isPlanetWorld(worldName)) return null;
        try {
            return UUID.fromString(worldName.substring(WORLD_PREFIX.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}