package gg.mylittleplanet.skyblock.planet;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.world.PlanetWorldManager;
import gg.mylittleplanet.toolkit.data.DataMapManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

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
     * Checks if a planet with the given ID exists in the cache.
     * If the planet is not in the cache, it will check the database and resolve all the data
     * which are then put into a new instance of PlanetInstance.
     *
     * @param planetId The UUID of the planet to check
     * @return true if the planet exists, false otherwise
     */
    public @NotNull CompletableFuture<@Nullable PlanetInstance> resolvePlanetAsync(@NotNull UUID planetId) {
        if (this.has(planetId)) {
            final PlanetInstance planetInstance = this.get(planetId);
            return CompletableFuture.completedFuture(planetInstance);
        }

        final CompletableFuture<PlanetInstance> future = new CompletableFuture<>();

        planetWorldManager.getPlanetWorldAsync(planetId).thenAccept(planetWorld -> {
            if (planetWorld == null) {
                future.complete(null);
                return;
            }

            final PlanetData planetData = planetDataManager.get(planetId);
            if (planetData == null) {
                future.complete(null);
                return;
            }

            final PlanetInstance planetInstance = new PlanetInstance(planetWorld, planetData);
            this.add(planetId, planetInstance);

            future.complete(planetInstance);
        }).exceptionally(ex -> {
            future.completeExceptionally(ex);
            return null;
        });

        return future;
    }

    /**
     * Creates a new planet asynchronously based on the provided planet data.
     * This method will create a new world for the planet and save the planet data to the database.
     *
     * @param planetData The data for the new planet
     * @return A CompletableFuture that will complete with the created PlanetInstance or null if creation failed
     */
    public @NotNull CompletableFuture<@Nullable PlanetInstance> createNewPlanetAsync(@NotNull PlanetData planetData) {
        final CompletableFuture<PlanetInstance> future = new CompletableFuture<>();

        final UUID planetId = planetData.getPlanetId();

        System.out.println("BEFORE CREATE PLANET");
        planetWorldManager.createPlanetWorldAsync(planetId, planetData.getTemplateName()).thenAccept(world -> {
            System.out.println("AFTER CREATE PLANET = " + world);
            if (world == null) {
                future.complete(null);
                return;
            }

            final PlanetInstance planetInstance = new PlanetInstance(world, planetData);
            this.add(planetId, planetInstance);

            // Save the planet data to the cache and database
            planetDataManager.add(planetId, planetData);
            planetDataManager.savePlanet(planetData);

            future.complete(planetInstance);
        }).exceptionally(ex -> {
            logger.log(Level.SEVERE, "Failed to create new planet for ID: " + planetId, ex);
            future.completeExceptionally(ex);
            return null;
        });

        return future;
    }

    /**
     * Shuts down all planets which involve the given player and are no longer in use.
     * Planets are considered no longer in use if there are no online members left except the player in question.
     * This will save the planet data and remove it from the cache if there are no online members left.
     *
     * @param playerId The UUID of the player whose planets should be shut down
     */
    public void shutdownPlanetsForPlayer(@NotNull UUID playerId) {
        final Set<PlanetData> planetDataList = planetDataManager.getPlanetsInvolvingPlayer(playerId);
        System.out.println("PLANET DATA LIST: " + planetDataList.size());
        System.out.println("ALL PLANETS DATA LIST " + planetDataManager.getMap());

        for (PlanetData planetData : planetDataList) {
            final UUID planetId = planetData.getPlanetId();
            this.resolvePlanetAsync(planetId).thenAccept(planetInstance -> {
                final long onlineMembers = planetInstance.getOnlineMembers(true).stream()
                        .filter(player -> !playerId.equals(player.getUniqueId()))
                        .count();
                System.out.println("ONLINE MEMBERS: " + onlineMembers);

                // the planet can be unloaded if there are no online members except the leaving player
                if (onlineMembers == 0) {
                    planetDataManager.savePlanet(planetData);
                    planetDataManager.removeFromCache(playerId);

                    planetWorldManager.saveWorldAsync(planetId, true);

                    this.remove(playerId);
                    logger.info("Shut down planet with ID: " + planetData);
                }
            });
        }
    }
}
