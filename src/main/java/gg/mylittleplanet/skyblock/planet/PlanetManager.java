package gg.mylittleplanet.skyblock.planet;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.server.ProtocolServerData;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.event.PlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.exception.PlanetLockedException;
import gg.mylittleplanet.skyblock.planet.exception.PlanetNoRemoteServerException;
import gg.mylittleplanet.skyblock.planet.exception.PlanetNotCreatedException;
import gg.mylittleplanet.skyblock.planet.remote.ForwardPlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetBankSetBalanceEvent;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Combines the usage of world and data managers to have a complete control over planets.
 * This manager handles the creation, retrieval, and shutdown of planets.
 */
public class PlanetManager extends DataMapManager<UUID, PlanetInstance> {
    private final @NotNull MLPSkyblock plugin;
    private final @NotNull PlanetDataManager planetDataManager;
    private final @NotNull PlanetWorldManager planetWorldManager;
    private final @NotNull MLPPlayerManager playerManager;
    private final @NotNull TaskScheduler taskScheduler;

    public PlanetManager(@NotNull MLPSkyblock plugin) {
        this.plugin = plugin;
        this.planetDataManager = plugin.getPlanetDataManager();
        this.planetWorldManager = plugin.getPlanetWorldManager();
        this.playerManager = plugin.getPlayerManager();
        this.taskScheduler = plugin.getTaskScheduler();

        this.runActiveCheckTask();
    }

    private void runActiveCheckTask() {
        plugin.getTaskScheduler().schedule(Tasks.timerAsync(plugin, 20, 20, ctx ->
                this.getMap().entrySet().stream()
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
                            this.shutdownPlanet(planetInstance);
                        })
        ));
    }

    /**
     * Runs an action either on a local planet instance or on remote planet data,
     * depending on where the planet is currently loaded.
     * If the planet is not loaded anywhere, a message is sent to the initiator.
     *
     * @param actionId       The unique identifier for the action being performed (for logging/debugging purposes)
     * @param initiator      The command sender who initiated the action
     * @param planetId       The UUID of the planet
     * @param localAction    The action to run if the planet is loaded locally.
     *                       First parameter is the server hosting the planet, second is the planet instance
     * @param remoteAction   The action to run if the planet is loaded remotely
     * @param fallbackAction The action to run if any error occurs (e.g., planet not created or no remote server available)
     *                       Do note that there are already messages sent to the initiator in those cases.
     *                       This should be used only in cases where additional handling is needed.
     * @implNote THIS ACTION IS THREAD-BLOCKING AND THUS SHOULD BE RAN ASYNC.
     * DO ALSO NOTE THAT THIS MIGHT LOAD THE PLANET IF IT WAS NOT LOADED ANYWHERE.
     */
    public void runActionLocalOrRemoteSync(@NotNull String actionId,
                                           @NotNull CommandSender initiator,
                                           @NotNull UUID planetId,
                                           @NotNull Consumer<@NotNull PlanetInstance> localAction,
                                           @NotNull BiConsumer<@NotNull String, @NotNull RemotePlanetData> remoteAction,
                                           @NotNull Runnable fallbackAction
    ) {
        try {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_ACTION,
                    "Running action '" + actionId + "' for planet ID: " + planetId
            );
            this.runActionLocalOrRemoteSync(planetId, localAction, remoteAction);
        } catch (PlanetNoRemoteServerException e) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLANET_ACTION,
                    initiator,
                    "Unable to find an available server for planet ID: " + e.getPlanetId() + " during action: " + actionId
            );
            fallbackAction.run();
        } catch (PlanetNotCreatedException e) {
            // FIXME don't send this to everyone! The initiator might not be planet owner, but just warping for example
            initiator.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
            if (initiator instanceof Player player)
                MLPSkyblock.INSTANCE.getSounds().get("planet-not-created").play(player);
            fallbackAction.run();
        }
    }

    /**
     * Runs an action either on a local planet instance or on remote planet data,
     * depending on where the planet is currently loaded.
     * If the planet is not loaded anywhere, a PlanetNotLoadedAnywhereException is thrown.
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
        final ForwardPlanetManager forwardPlanetManager = plugin.getForwardPlanetManager();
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
                final RemotePlanetData remotePlanetData = forwardPlanetManager.forwardPlanetLoad(null, serverId, planetId).join();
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
     * Retrieves all planets that involve a specific player. The player is either a member or the owner of the planet.
     *
     * @param playerId The UUID of the player to check.
     * @return A set of PlanetInstance objects that involve the specified player.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull PlanetInstance> getLoadedPlanetsInvolvingPlayer(@NotNull UUID playerId) {
        return this.getValues().stream()
                .filter(planet -> planet.getPlanetData().getMembersUUIDs(true).contains(playerId))
                .collect(Collectors.toUnmodifiableSet());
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
     * Loads a planet if it is not currently loaded on any server.
     * This method checks if the planet is managed remotely and if so, it does nothing.
     * If the planet is not managed remotely, it will attempt to load the planet locally.
     *
     * @param playerId The UUID of the player who initiated this
     * @param planetId The UUID of the planet to load
     * @return A CompletableFuture that will complete with true if the planet was loaded, or false if it was already loaded or managed remotely.
     * Can also complete with an exception if an error occurs during loading.
     */
    public @NotNull CompletableFuture<@NotNull Boolean> loadPlanetIfNotLoadedAnywhere(@NotNull UUID playerId, @NotNull UUID planetId) throws PlanetNoRemoteServerException {
        if (this.has(planetId)) return CompletableFuture.completedFuture(false);

        final RemotePlanetManager remotePlanetManager = plugin.getRemotePlanetManager();
        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
        System.out.println("Finding target server: " + targetServer);
        if (targetServer != null) return CompletableFuture.completedFuture(false);

        if (!INSTANCE.getServerType().isHostMode()) {
            final Optional<ProtocolServerData> server = plugin.getRemoteServerManager().findHostModeServer(false);
            if (server.isEmpty()) {
                throw new PlanetNoRemoteServerException(planetId);
            }

            final String serverId = server.get().serverId();
            return plugin.getForwardPlanetManager().forwardPlanetLoad(playerId, serverId, planetId)
                    .thenApply(Objects::nonNull);
        }

        return this.resolveLocalPlanetInstanceAsync(null, planetId)
                .thenCompose(planetInstance -> CompletableFuture.completedFuture(planetInstance != null));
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
        if (this.has(planetId))
            return CompletableFuture.completedFuture(this.get(planetId));

        return CompletableFuture.supplyAsync(() -> {
                    try {
                        return planetDataManager.getSafely(planetId, true);
                    } catch (PlanetLockedException ignored) {
                        if (initiator != null)
                            initiator.sendMessage(ColorUtils.color(
                                    MLPMessages.PLANET_LOADED_BY_OTHER_SERVER.get()
                            ));
                        return null;
                    }
                })
                .thenCompose(planetData -> {
                    if (planetData == null) {
                        if (initiator != null)
                            initiator.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                        if (initiator instanceof Player player)
                            MLPSkyblock.INSTANCE.getSounds().get("planet-not-created").play(player);
                        return CompletableFuture.completedFuture(null);
                    }

                    // Compose with planet world retrieval
                    return planetWorldManager.getPlanetWorldAsync(planetId)
                            .thenCompose(planetWorld -> {
                                if (planetWorld == null) {
                                    ErrorLog.unexpectedError(
                                            DebugSourceImpl.PLANET_WORLD,
                                            initiator,
                                            "Planet world is null for planet ID: " + planetId
                                    );
                                    return CompletableFuture.completedFuture(null);
                                }

                                final PlanetInstance planetInstance = new PlanetInstance(planetWorld, planetId);
                                this.add(planetId, planetInstance);

                                // Fire the event
                                new PlanetLoadEvent(planetInstance).callEvent();

                                return CompletableFuture.completedFuture(planetInstance);
                            }).exceptionally(throwable -> {
                                ErrorLog.unexpectedError(
                                        DebugSourceImpl.PLANET_WORLD,
                                        "Failed to load planet world for ID: " + planetId,
                                        throwable
                                );
                                return null;
                            });
                })
                .exceptionally(ex -> {
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLANET_WORLD,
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
                    if (world == null)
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

                    return CompletableFuture.completedFuture(planetInstance);
                })
                .exceptionally(ex -> {
                    ErrorLog.unexpectedError(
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
     */
    public void shutdownPlanet(@NotNull PlanetInstance planetInstance) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_INSTANCE,
                "Shutting down planet with ID: " + planetInstance.getPlanetId()
        );
        final UUID planetId = planetInstance.getPlanetId();
        planetInstance.shutdown();

        final PlanetData planetData = planetInstance.getPlanetData();
        planetData.setLockedBy(null);
        planetDataManager.saveValue(planetData);
        planetDataManager.removeFromCache(planetId);

        planetWorldManager.saveWorldAsync(planetId, true)
                .exceptionally(throwable -> {
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLANET_WORLD,
                            "Failed to save planet world for ID: " + planetId,
                            throwable
                    );
                    return false;
                });

        this.remove(planetId);

        DEBUG_LOGGER.info(DebugSourceImpl.PLANET_INSTANCE, "Shut down planet with ID: " + planetId);
    }

    public void serverShutdown() {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_INSTANCE,
                "Shutting down all planet instances due to server shutdown."
        );
        for (PlanetInstance instance : this.getValues()) {
            instance.shutdown();

            final PlanetData planetData = instance.getPlanetData();
            planetData.setLockedBy(null);

            // this forces the active planets to save their data
            // PlanetWorldManager will handle the final shutdown
            this.planetDataManager.add(instance.getPlanetId(), planetData);
        }

        this.clear();
    }

    public void addOnlineMemberToPlanet(@NotNull UUID playerId) {
        this.getLoadedPlanetsInvolvingPlayer(playerId)
                .forEach(planetInstance ->
                        planetInstance.addOnlineMember(playerId)
                );
    }

    public void purgePlanet(@NotNull UUID planetId) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_INSTANCE,
                "Purging planet with ID: " + planetId
        );
        final PlanetInstance instance = this.getAndRemove(planetId);
        if (instance != null) {
            instance.shutdown();
            if (Bukkit.isPrimaryThread())
                this.unloadPlanetWorld(instance);
            else taskScheduler.schedule(Tasks.sync(plugin, ctx -> this.unloadPlanetWorld(instance)));
        }
        planetDataManager.remove(planetId);
        planetDataManager.saveAction();
    }

    private void unloadPlanetWorld(PlanetInstance instance) {
        Bukkit.unloadWorld(instance.getWorldInstance().getName(), false);
    }

    /**
     * Shuts down all planets which involve the given player and are no longer in use.
     * Planets are considered no longer in use if there are no online members after the player in question is removed.
     * This will save the planet data and remove it from the cache if there are no online members left.
     *
     * @param playerId The UUID of the player whose planets should be shut down
     */
    public void shutdownInactivePlanetsForPlayer(@NotNull UUID playerId) {
        final Set<PlanetInstance> planetDataList = this.getLoadedPlanetsInvolvingPlayer(playerId);

        for (PlanetInstance planetInstance : planetDataList) {
            final UUID planetId = planetInstance.getPlanetId();

            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_INSTANCE,
                    "Testing possible shutdown of planet with ID: " + planetId + " for player ID: " + playerId + "." +
                            " Is planet currently active? " + planetInstance.isPlanetActive()
            );
            planetInstance.removeOnlineMember(playerId);
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_INSTANCE,
                    "After removal online member, is planet with ID: " + planetId + " still active? " + planetInstance.isPlanetActive()
            );
            if (!planetInstance.isPlanetActive())
                this.shutdownPlanet(planetInstance);
        }
    }

    /**
     * Modifies the bank balance of a planet asynchronously by the specified amount.
     * If the planet is managed remotely, it will update the balance on the remote server.
     * Otherwise, it will update the balance in the local database.
     *
     * @param planetId The UUID of the planet whose bank balance is to be modified
     * @param amount   The amount to modify the bank balance by (can be positive or negative)
     * @return A CompletableFuture that will complete with the new bank balance of the planet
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
                remoteEventBus.postToServer(new RemotePlanetBankSetBalanceEvent(planetId, newBalance), targetServer);
                // FIXME maybe could benefit from a response event to confirm the change?? This is a pretty critical operation after all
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
            return planetData.getBankBalance();
        });
    }
}