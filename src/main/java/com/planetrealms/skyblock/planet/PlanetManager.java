package com.planetrealms.skyblock.planet;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.event.planet.UpstreamPlanetCreateEvent;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataListener;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.event.PlanetCreateEvent;
import com.planetrealms.skyblock.planet.event.PlanetLoadEvent;
import com.planetrealms.skyblock.planet.exception.PlanetLockedException;
import com.planetrealms.skyblock.planet.exception.PlanetNoRemoteServerException;
import com.planetrealms.skyblock.planet.exception.PlanetNotCreatedException;
import com.planetrealms.skyblock.planet.remote.ForwardPlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetBankSetBalanceEvent;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetPurgeEvent;
import com.planetrealms.skyblock.planet.world.PlanetWorldManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.toolkit.message_queue.RemoteEventBus;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.LocationDataParser;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletionException;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Combines the usage of world and data managers to have a complete control over planets.
 * This manager handles the creation, retrieval, and shutdown of planets.
 */
public class PlanetManager extends DataMapManager<UUID, PlanetInstance> {
    private final @NotNull PRSkyblock plugin;
    private final @NotNull PlanetDataManager planetDataManager;
    private final @NotNull PlanetWorldManager planetWorldManager;
    private final @NotNull PRPlayerManager playerManager;
    private final @NotNull TaskScheduler taskScheduler;
    private final @NotNull ForwardPlanetManager forwardPlanetManager;
    private final @NotNull Map<UUID, CompletableFuture<Boolean>> ongoingPurges = new ConcurrentHashMap<>();

    /**
     * The shared purge-state check for planet and world lifecycle operations.
     */
    public boolean isPlanetBeingPurged(@NotNull UUID planetId) {
        return ongoingPurges.containsKey(planetId);
    }

    public PlanetManager(@NotNull PRSkyblock plugin) {
        this.plugin = plugin;
        this.planetDataManager = plugin.getPlanetDataManager();
        this.planetWorldManager = plugin.getPlanetWorldManager();
        this.playerManager = plugin.getPlayerManager();
        this.taskScheduler = plugin.getTaskScheduler();
        this.forwardPlanetManager = plugin.getForwardPlanetManager();

        this.runActiveCheckTask();
    }

    private void runActiveCheckTask() {
        plugin.getTaskScheduler().schedule(Tasks.timerAsync(plugin, 20, 20, _ ->
                this.getMap().entrySet().stream()
                        // Ignore instances being shut down for purge.
                        .filter(entry -> !ongoingPurges.containsKey(entry.getKey()))
                        // only check inactive planets
                        .filter(entry -> !entry.getValue().isPlanetActive())
                        // wait 20 seconds before checking activity
                        .filter(entry -> entry.getValue().getInitTime() + 20_000 < System.currentTimeMillis())
                        .forEach(entry -> {
                            // shutdown inactive planets
                            final PlanetInstance planetInstance = entry.getValue();
                            DEBUG_LOGGER.info(
                                    DebugSourceImpl.PLANET_INSTANCE,
                                    "Shutting down inactive planet with ID: " + entry.getKey() + " using active check task."
                            );
                            // planet shutdown needs to be called sync
                            plugin.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                                    this.shutdownPlanetSync(planetInstance)
                            ));
                        })
        ));
    }

    /**
     * Runs an action either on a local planet instance or on remote planet data,
     * depending on where the planet is currently loaded.
     * If the planet is not loaded anywhere, a message is sent to the initiator.
     *
     * @param actionId        The unique identifier for the action being performed (for logging/debugging purposes)
     * @param initiator       The command sender who initiated the action
     * @param planetId        The UUID of the planet
     * @param localAction     The action to run if the planet is loaded locally.
     *                        First parameter is the server hosting the planet, second is the planet instance
     * @param remoteAction    The action to run if the planet is loaded remotely
     * @param fallbackAction  The action to run if any error occurs (e.g., planet not created or no remote server available)
     *                        Do note that there are already messages sent to the initiator in those cases.
     *                        This should be used only in cases where additional handling is needed.
     * @param ownPlanetAction Whether the player is this action for his own planet (or for one he's a member of) or not.
     * @implNote THIS ACTION IS THREAD-BLOCKING AND THUS SHOULD BE RAN ASYNC.
     * DO ALSO NOTE THAT THIS MIGHT LOAD THE PLANET IF IT WAS NOT LOADED ANYWHERE.
     */
    public void runActionLocalOrRemoteSync(@NotNull String actionId,
                                           @NotNull CommandSender initiator,
                                           @NotNull UUID planetId,
                                           @NotNull Consumer<@NotNull PlanetInstance> localAction,
                                           @NotNull BiConsumer<@NotNull String, @NotNull RemotePlanetData> remoteAction,
                                           @NotNull Runnable fallbackAction,
                                           // FIXME this param could be done better
                                           boolean ownPlanetAction
    ) {
        try {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_ACTION,
                    "Running action '" + actionId + "' for planet ID: " + planetId
            );
            this.runActionLocalOrRemoteSync(planetId, localAction, remoteAction);
        } catch (PlanetNoRemoteServerException e) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_ACTION,
                    initiator,
                    "Unable to find an available server for planet ID: " + e.getPlanetId() + " during action: " + actionId
            );
            fallbackAction.run();
        } catch (PlanetNotCreatedException e) {
            if (ownPlanetAction)
                initiator.sendMessage(ColorUtils.color(PRMessages.PLANET_NOT_CREATED.get()));
            else
                initiator.sendMessage(ColorUtils.color(PRMessages.PLANET_NOT_CREATED_OTHER.get()));

            if (initiator instanceof Player player)
                PRSkyblock.INSTANCE.getSounds().get("planet-not-created").play(player);

            fallbackAction.run();
        }
    }

    /**
     * Runs an action either on a local planet instance or on remote planet data,
     * depending on where the planet is currently loaded.
     *
     * @param planetId     The UUID of the planet
     * @param localAction  The action to run if the planet is loaded locally.
     *                     First parameter is the server hosting the planet, second is the planet instance
     * @param remoteAction The action to run if the planet is loaded remotely
     * @implNote THIS ACTION IS THREAD-BLOCKING AND THUS SHOULD BE RAN ASYNC.
     * DO ALSO NOTE THAT THIS MIGHT LOAD THE PLANET IF IT WAS NOT LOADED ANYWHERE.
     */
    public void runActionLocalOrRemoteSync(@NotNull UUID planetId,
                                           @NotNull Consumer<@NotNull PlanetInstance> localAction,
                                           @NotNull BiConsumer<@NotNull String, @NotNull RemotePlanetData> remoteAction
    ) throws PlanetNoRemoteServerException, PlanetNotCreatedException {
        // these are null when the constructor is called so i moved them here for now
        final RemoteServerManager remoteServerManager = plugin.getRemoteServerManager();
        final RemotePlanetManager remotePlanetManager = plugin.getRemotePlanetManager();
        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

        if (targetServer != null) {
            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            if (remotePlanetData != null) {
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLANET_ACTION,
                        "Running remote action for planet ID: " + planetId + " on server: " + targetServer
                );
                remoteAction.accept(targetServer, remotePlanetData);
                return;
            }
        }

        if (!INSTANCE.getServerType().isHostMode()) {
            final Optional<ProtocolServerData> server = remoteServerManager.findHostModeServer(false);
            if (server.isEmpty())
                throw new PlanetNoRemoteServerException(planetId);

            final String serverId = server.get().serverId();

            try {
                final RemotePlanetData remotePlanetData = forwardPlanetManager.forwardPlanetLoad(planetId, serverId).join();
                if (remotePlanetData == null)
                    throw new PlanetNotCreatedException(planetId);

                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLANET_ACTION,
                        "Running forwarded remote action for planet ID: " + planetId + " on server: " + serverId
                );
                remoteAction.accept(serverId, remotePlanetData);
            } catch (CompletionException e) {
                final Throwable cause = e.getCause();
                if (cause instanceof PlanetNotCreatedException)
                    throw (PlanetNotCreatedException) cause;
                else throw e;
            }
            return;
        }

        // If the planet is not loaded on a remote server try to see if it's loaded on this server
        // If the planet is not even here it will load it from the database on this server
        try {
            final PlanetInstance planetInstance = this.resolveLocalPlanetInstanceAsync(null, planetId).join();
            if (planetInstance == null)
                throw new PlanetNotCreatedException(planetId);

            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_ACTION,
                    "Running local action for planet ID: " + planetId + " on this server."
            );
            localAction.accept(planetInstance);
        } catch (CompletionException e) {
            final Throwable cause = e.getCause();
            if (cause instanceof PlanetNotCreatedException)
                throw (PlanetNotCreatedException) cause;
            else throw e;
        }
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
        final UUID worldPlanetId = planetWorldManager.getPlanetOwnerId(worldName);
        return planetId.equals(worldPlanetId);
    }

    /**
     * Returns the instance from the world name. This is done by trying to parse the world name as a UUID.
     * and then checking the local cache for the planet instance.
     *
     * @param worldName the name of the world, which is expected to be a UUID
     * @return the PlanetInstance if it exists, or null if it does not
     */
    public @Nullable PlanetInstance getInstanceFromWorld(@NotNull String worldName) {
        // world with UUID name are planet worlds
        try {
            return this.get(planetWorldManager.getPlanetOwnerId(worldName));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Checks if a planet with the given ID exists in the cache.
     * If the planet is not in the cache, it will check the database and resolve all the data
     * which are then put into a new instance of PlanetInstance.
     *
     * @param initiator The one who initiated the request (for logging purposes)
     * @param planetId  The UUID of the planet to check
     * @return A CompletableFuture that will complete with the PlanetInstance if it exists, or null if it does not
     */
    public @NotNull CompletableFuture<@Nullable PlanetInstance> resolveLocalPlanetInstanceAsync(@Nullable CommandSender initiator, @NotNull UUID planetId) {
        if (ongoingPurges.containsKey(planetId))
            return CompletableFuture.completedFuture(null);

        if (this.has(planetId))
            return CompletableFuture.completedFuture(this.get(planetId));

        return CompletableFuture.supplyAsync(() -> {
                    try {
                        return planetDataManager.getSafely(planetId, true);
                    } catch (PlanetLockedException ignored) {
                        if (initiator != null)
                            initiator.sendMessage(ColorUtils.color(
                                    PRMessages.PLANET_LOADED_BY_OTHER_SERVER.get()
                            ));
                        return null;
                    }
                })
                .thenCompose(planetData -> {
                    if (planetData == null) {
                        if (initiator != null)
                            initiator.sendMessage(ColorUtils.color(PRMessages.PLANET_NOT_CREATED.get()));
                        if (initiator instanceof Player player)
                            PRSkyblock.INSTANCE.getSounds().get("planet-not-created").play(player);
                        return CompletableFuture.completedFuture(null);
                    }

                    // Compose with planet world retrieval
                    return planetWorldManager.getPlanetWorldAsync(planetId)
                            .thenCompose(planetWorld -> {
                                if (planetWorld == null) {
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.PLANET_INSTANCE,
                                            initiator,
                                            "Planet world is null for planet ID: " + planetId
                                    );
                                    return CompletableFuture.completedFuture(null);
                                }

                                if (ongoingPurges.containsKey(planetId))
                                    return CompletableFuture.completedFuture(null);

                                final PlanetInstance planetInstance = new PlanetInstance(planetWorld, planetId);
                                this.add(planetId, planetInstance);

                                // Fire the event
                                new PlanetLoadEvent(planetInstance).callEvent();

                                return CompletableFuture.completedFuture(planetInstance);
                            }).exceptionally(throwable -> {
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.PLANET_INSTANCE,
                                        "Failed to load planet world for ID: " + planetId,
                                        throwable
                                );
                                return null;
                            });
                })
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Failed to resolve planet instance for ID: " + planetId,
                            ex
                    );
                    return null;
                });
    }

    /**
     * Creates a new planet asynchronously based on the provided planet data.
     * This method will create a new world for the planet and save the planet data to the database.
     *
     * @param planetData The data for the new planet
     * @return A CompletableFuture that will complete with the created PlanetInstance or null if creation failed
     */
    public @NotNull CompletableFuture<@Nullable PlanetInstance> createNewPlanetInstanceAsync(@NotNull PlanetData planetData) {
        final UUID planetId = planetData.getPlanetId();

        return planetWorldManager.createPlanetWorldAsync(planetId, planetData.getTemplateName())
                .thenCompose(world -> {
                    if (world == null || this.isPlanetBeingPurged(planetId))
                        return CompletableFuture.completedFuture(null);

                    planetData.setPlanetHomeLocation(
                            LocationDataParser.fromBukkitLocation(world.getBukkitWorld().getSpawnLocation())
                    );

                    // Save the planet data to the cache and database
                    planetDataManager.add(planetId, planetData);
                    planetDataManager.saveValue(planetData);

                    final PlanetInstance planetInstance = new PlanetInstance(world, planetId);
                    this.add(planetId, planetInstance);

                    // Fire the event
                    new PlanetCreateEvent(planetInstance).callEvent();
                    INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlanetCreateEvent(planetId));

                    return CompletableFuture.completedFuture(planetInstance);
                })
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Failed to create new planet instance for ID: " + planetId,
                            ex
                    );
                    return null;
                });
    }

    /**
     * Shuts down the given planet instance.
     * This will save the planet data, remove it from the cache, and save the world asynchronously.
     *
     * @param planetInstance The PlanetInstance to shut down
     * @throws IllegalStateException if called from a non-main thread
     * @implSpec This method must be called from the main thread. It will throw an IllegalStateException if called from a non-main thread.
     */
    public CompletableFuture<Void> shutdownPlanetSync(@NotNull PlanetInstance planetInstance) {
        return this.shutdownPlanetSync(planetInstance, true);
    }

    private CompletableFuture<Void> shutdownPlanetSync(@NotNull PlanetInstance planetInstance, boolean releaseLock) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_INSTANCE,
                "Shutting down planet with ID: " + planetInstance.getPlanetId()
        );

        if (!Bukkit.isPrimaryThread())
            throw new IllegalStateException("PlanetManager#shutdownPlanetSync must be called from the main thread.");

        final UUID planetId = planetInstance.getPlanetId();
        final CompletableFuture<Void> playerTransfers = planetInstance.shutdownSync();

        // The proxy replies after attempting the redirects. Even a non-null
        // destination response is not proof that every player disconnected.
        return playerTransfers.handle((ignored, error) -> {
                    if (error != null)
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_INSTANCE,
                                "Failed to transfer all players away from planet " + planetId,
                                error
                        );
                    return null;
                })
                .thenCompose(ignored -> CompletableFuture.runAsync(() -> {
                    final PlanetData planetData = planetInstance.getPlanetData();
                    if (releaseLock)
                        planetData.setLockedBy(null);
                    planetDataManager.saveValue(planetData);
                    planetDataManager.removeFromCache(planetId);
                }))
                .thenCompose(ignored -> planetWorldManager.saveWorldAsync(planetId, true))
                .thenAccept(savedAndUnloaded -> {
                    if (!savedAndUnloaded && !releaseLock)
                        throw new IllegalStateException("Failed to save and unload planet world for purge: " + planetId);

                    this.remove(planetId);
                    DEBUG_LOGGER.info(DebugSourceImpl.PLANET_INSTANCE, "Shut down planet with ID: " + planetId);
                });
    }

    public void serverShutdown() {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_INSTANCE,
                String.format(
                        "Shutting down all %s planet instances due to server shutdown.",
                        this.getValues().size()
                )
        );
        for (PlanetInstance instance : this.getValues()) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_INSTANCE,
                    "Handling %s players on planet with ID: %s before shutdown.".formatted(
                            instance.getWorldInstance().getBukkitWorld().getPlayers().size(),
                            instance.getPlanetId()
                    )
            );
            instance.getWorldInstance().getBukkitWorld().getPlayers().forEach(player ->
                    PlanetDataListener.handlePlanetLeave(
                            player,
                            instance.getPlanetData(),
                            LocationDataParser.fromBukkitLocation(player.getLocation())
                    )
            );
            instance.shutdownSync();

            final PlanetData planetData = instance.getPlanetData();
            planetData.setLockedBy(null);
        }

        this.clear();
    }

    /**
     * Purges the planet on its hosting server. Wait for regular instance shutdown
     * before unloading and deleting its world, then remove the database record.
     *
     * @return true only after the world and database have both been deleted
     */
    public @NotNull CompletableFuture<Boolean> purgePlanetAsync(@NotNull UUID planetId) {
        final CompletableFuture<Boolean> result = new CompletableFuture<>();
        final CompletableFuture<Boolean> running = ongoingPurges.putIfAbsent(planetId, result);
        if (running != null)
            return running;

        try {
            this.performPlanetPurgeAsync(planetId).whenComplete((success, error) -> {
                if (error != null) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Planet purge failed for " + planetId, error);
                    result.complete(false);
                } else {
                    result.complete(Boolean.TRUE.equals(success));
                }
                ongoingPurges.remove(planetId, result);
            });
        } catch (Exception ex) {
            DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to start planet purge for " + planetId, ex);
            result.complete(false);
            ongoingPurges.remove(planetId, result);
        }
        return result;
    }

    private @NotNull CompletableFuture<Boolean> performPlanetPurgeAsync(@NotNull UUID planetId) {
        final CompletableFuture<Void> shutdownComplete = new CompletableFuture<>();
        taskScheduler.schedule(Tasks.sync(plugin, _ -> {
            try {
                final PlanetInstance instance = this.get(planetId);
                if (instance == null) {
                    // A planet may exist in storage without a loaded instance.
                    shutdownComplete.complete(null);
                } else {
                    this.shutdownPlanetSync(instance, false).whenComplete((ignored, error) -> {
                        if (error != null)
                            shutdownComplete.completeExceptionally(error);
                        else
                            shutdownComplete.complete(null);
                    });
                }
            } catch (Exception ex) {
                shutdownComplete.completeExceptionally(ex);
            }
        }));

        // Do not delete while an older asynchronous world read or clone can still
        // schedule a Bukkit load after the purge has completed.
        return planetWorldManager.awaitPendingWorldLoadsAsync(planetId)
                .thenCompose(ignored -> shutdownComplete)
                .thenCompose(ignored -> planetWorldManager.deletePlanetWorldAsync(planetId))
                .thenCompose(worldDeleted -> {
                    if (!worldDeleted)
                        return CompletableFuture.completedFuture(false);

                    return CompletableFuture.supplyAsync(() -> {
                        this.remove(planetId);

                        // remove() marks the ID for deletion even if it was never cached here.
                        planetDataManager.remove(planetId);
                        if (!planetDataManager.saveAction()) {
                            DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Failed to delete database data for planet " + planetId);
                            return false;
                        }

                        planetDataManager.setCachedPlanetTag(planetId, null);
                        plugin.getRemoteEventBus().post(new RemotePlanetPurgeEvent(planetId));
                        DEBUG_LOGGER.info(DebugSourceImpl.PLANET_INSTANCE, "Purged planet " + planetId);
                        return true;
                    });
                })
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE, "Planet purge failed for " + planetId, ex);
                    return false;
                });
    }

    /**
     * Modifies the bank balance of a planet asynchronously by the specified amount.
     * If the planet is managed remotely, it will update the balance on the remote server.
     * Otherwise, it will update the balance in the local database.
     *
     * @param planetId The UUID of the planet whose bank balance is to be modified
     * @param amount   The amount to modify the bank balance by (can be positive or negative)
     * @return A CompletableFuture that will complete with the new bank balance of the planet or null if the operation failed
     */
    public @NotNull CompletableFuture<@Nullable Long> modifyPlanetBankBalanceAsync(@NotNull UUID planetId, long amount) {
        return CompletableFuture.supplyAsync(() -> {
            final RemotePlanetManager remotePlanetManager = plugin.getRemotePlanetManager();
            final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

            if (targetServer != null) {
                final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                final long planetBankBalance = remotePlanetData.getBankBalance();
                final long newBalance = planetBankBalance + amount;

                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLANET_BANK,
                        "Modifying bank balance for planet ID: " + planetId +
                                " on remote server: " + targetServer +
                                " from " + planetBankBalance +
                                " to " + newBalance
                );

                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                final boolean success = remoteEventBus.postToServerAndWaitForResponse(
                        new ForwardPlanetBankSetBalanceEvent(planetId, newBalance),
                        targetServer
                ).join();
                if (!success) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_BANK,
                            "Failed to update bank balance for planet ID: " + planetId + " on remote server: " + targetServer
                    );
                    return null;
                }

                return newBalance;
            }

            final PlanetData planetData = planetDataManager.get(planetId, false);
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_BANK,
                    "Modifying bank balance for planet ID: " + planetId +
                            " locally from " + planetData.getBankBalance() +
                            " to " + (planetData.getBankBalance() + amount)
            );
            planetData.setBankBalance(planetData.getBankBalance() + amount);
            planetDataManager.saveValue(planetData);

            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_BANK,
                    "New bank balance for planet ID: " + planetId + " is " + planetData.getBankBalance()
            );
            return planetData.getBankBalance();
        });
    }
}
