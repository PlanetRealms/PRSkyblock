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

    public @NotNull CompletableFuture<@Nullable PlanetInstance> createNewPlanetAsync(@NotNull PlanetData planetData) {
        final CompletableFuture<PlanetInstance> future = new CompletableFuture<>();

        final UUID planetId = planetData.getPlanetId();

        planetWorldManager.createPlanetWorldAsync(planetId, planetData.getTemplateName()).thenAccept(world -> {
            if (world == null) {
                future.complete(null);
                return;
            }

            final PlanetInstance planetInstance = new PlanetInstance(world, planetData);
            this.add(planetId, planetInstance);

            // Save the planet data to the database
            planetDataManager.savePlanet(planetData);

            future.complete(planetInstance);
        }).exceptionally(ex -> {
            logger.log(Level.SEVERE, "Failed to create new planet for ID: " + planetId, ex);
            future.completeExceptionally(ex);
            return null;
        });

        return future;
    }

    public void shutdownPlanetsForPlayer(@NotNull UUID playerId) {
        final Set<PlanetData> planetDataList = planetDataManager.getPlanetsInvolvingPlayer(playerId);

        for (PlanetData planetData : planetDataList) {
            this.resolvePlanetAsync(planetData.getPlanetId()).thenAccept(planetInstance -> {
                final long onlineMembers = planetInstance.getOnlineMembers(true).stream()
                        .filter(player -> !playerId.equals(player.getUniqueId()))
                        .count();

                // the planet can be unloaded if there are no online members except the leaving player
                if (onlineMembers == 0)
                    planetDataManager.savePlanet(planetData);

                planetWorldManager.saveWorldAsync(planetData.getPlanetId(), true);

                this.remove(planetData.getPlanetId());
                logger.info("Shutting down planet with ID: " + planetData.getPlanetId());
            });
        }
    }
}
