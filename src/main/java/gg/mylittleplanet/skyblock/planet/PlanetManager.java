package gg.mylittleplanet.skyblock.planet;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.event.PlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.skyblock.world.PlanetWorldManager;
import gg.mylittleplanet.toolkit.data.DataMapManager;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.utils.UUIDUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Combines the usage of world and data managers to have a complete control over planets.
 * This manager handles the creation, retrieval, and shutdown of planets.
 */
public class PlanetManager extends DataMapManager<UUID, PlanetInstance> {
    private final @NotNull MLPSkyblock plugin;
    private final @NotNull Logger logger;
    private final @NotNull PlanetDataManager planetDataManager;
    private final @NotNull PlanetWorldManager planetWorldManager;

    public PlanetManager(@NotNull MLPSkyblock plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.planetDataManager = plugin.getPlanetDataManager();
        this.planetWorldManager = plugin.getPlanetWorldManager();
    }

    /**
     * Returns the planet id for the player.
     * This is done because a player can either have his own planet or be a member of a planet.
     * The member planet is prioritized over the player's own planet.
     *
     * @return the UUID of the planet where the player is a member or their own planet if no member planets exist.
     */
    public @NotNull UUID getPlanetIdForPlayer(@NotNull MLPPlayer player) {
        final boolean memberPlanetExists = !player.getMemberPlanets().isEmpty();
        return memberPlanetExists
                ? player.getMemberPlanets().getFirst()
                : player.getPlayerId();
    }

    /**
     * Returns the members of a planet by its ID.
     * We first check if the planet is managed remotely and if so, we retrieve the members from the remote data.
     * If the planet is not managed remotely, we retrieve the members from the local cache or load it from the database.
     *
     * @param planetId     the UUID of the planet
     * @param includeOwner whether to include the owner of the planet in the returned set of members
     * @return a set of UUIDs representing the members of the planet, or null if the planet does not exist
     */
    @Unmodifiable
    public @Nullable Set<@NotNull UUID> getPlanetMembers(@NotNull UUID planetId, boolean includeOwner) {
        final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
        final String remoteServer = INSTANCE.getRemotePlanetManager().getServerByPlanetId(planetId);
        Set<UUID> planetMembers;
        if (remoteServer != null) {
            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(remoteServer, planetId);
            planetMembers = remotePlanetData.getMemberUUIDs(includeOwner);
        } else {
            final PlanetData planetData = INSTANCE.getPlanetDataManager().get(planetId);

            if (planetData == null)
                return null;

            planetMembers = planetData.getMembersUUIDs(includeOwner);
        }

        return Set.copyOf(planetMembers);
    }

    /**
     * Checks if the given world name corresponds to a planet world.
     * This is done by checking if the world name is a valid UUID.
     *
     * @param worldName the name of the world to check
     * @return true if the world name is a valid UUID, false otherwise
     */
    public boolean isPlanetWorld(@NotNull String worldName) {
        return UUIDUtils.isValidUUID(worldName);
    }

    /**
     * Checks if the given world name corresponds to the planet world of the specified player.
     *
     * @param player    the player whose planet world is to be checked
     * @param worldName the name of the world to check against the player's planet world
     * @return true if the world name matches the player's planet world, false otherwise
     */
    public boolean isPlanetWorldOfPlayer(@NotNull MLPPlayer player, @NotNull String worldName) {
        final UUID planetId = this.getPlanetIdForPlayer(player);
        return planetId.toString().equals(worldName);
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
            return this.get(UUID.fromString(worldName));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Checks if a planet with the given ID exists in the cache.
     * If the planet is not in the cache, it will check the database and resolve all the data
     * which are then put into a new instance of PlanetInstance.
     *
     * @param planetId The UUID of the planet to check
     * @return A CompletableFuture that will complete with the PlanetInstance if it exists, or null if it does not
     */
    public @NotNull CompletableFuture<@Nullable PlanetInstance> resolveLocalPlanetInstanceAsync(@NotNull UUID planetId) {
        if (this.has(planetId))
            return CompletableFuture.completedFuture(this.get(planetId));

        return CompletableFuture.supplyAsync(() -> planetDataManager.get(planetId))
                .thenCompose(planetData -> {
                    if (planetData == null)
                        return CompletableFuture.completedFuture(null);

                    // Compose with planet world retrieval
                    return planetWorldManager.getPlanetWorldAsync(planetId)
                            .thenCompose(planetWorld -> {
                                if (planetWorld == null)
                                    return CompletableFuture.completedFuture(null);

                                final PlanetInstance planetInstance = new PlanetInstance(planetWorld, planetId);
                                this.add(planetId, planetInstance);

                                // Fire the event
                                new PlanetLoadEvent(planetInstance).callEvent();

                                return CompletableFuture.completedFuture(planetInstance);
                            }).exceptionally(throwable -> {
                                ErrorLog.unexpectedError("Failed to load planet world for ID: " + planetId, throwable);
                                return null;
                            });
                })
                .exceptionally(ex -> {
                    ErrorLog.unexpectedError("Failed to resolve planet instance for ID: " + planetId, ex);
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
                            LocationData.fromBukkitLocation(world.getBukkitWorld().getSpawnLocation())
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
                    ErrorLog.unexpectedError("Failed to create new planet instance for ID: " + planetId, ex);
                    return null;
                });
    }

    /**
     * Shuts down all planets which involve the given player and are no longer in use.
     * Planets are considered no longer in use if there are no online members left except the player in question.
     * This will save the planet data and remove it from the cache if there are no online members left.
     *
     * @param playerId The UUID of the player whose planets should be shut down
     */
    public void shutdownPlanetsForPlayer(@NotNull UUID playerId) {
        final Set<PlanetData> planetDataList = planetDataManager.getLoadedPlanetsInvolvingPlayer(playerId);

        for (PlanetData planetData : planetDataList) {
            final UUID planetId = planetData.getPlanetId();
            this.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planetInstance -> {
                final long onlineMembers = planetInstance.getOnlineMembers(true).stream()
                        .filter(player -> !playerId.equals(player.getUniqueId()))
                        .count();

                // the planet can be unloaded if there are no online members except the leaving player
                if (onlineMembers == 0) {
                    new PlanetShutdownEvent(planetInstance).callEvent();
                    planetInstance.shutdown();

                    planetDataManager.saveValue(planetData);
                    planetDataManager.removeFromCache(playerId);

                    planetWorldManager.saveWorldAsync(planetId, true)
                            .exceptionally(throwable -> {
                                ErrorLog.unexpectedError("Failed to save planet world for ID: " + planetId, throwable);
                                return false;
                            });

                    this.remove(playerId);

                    logger.info("Shut down planet with ID: " + planetId);
                }
            }).exceptionally(ex -> {
                ErrorLog.unexpectedError("Failed to shutdown planet for ID: " + planetId, ex);
                return null;
            });
        }
    }
}
