package gg.mylittleplanet.skyblock.planet.data;

import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.query.FindOptions;
import gg.mylittleplanet.morphia.query.MorphiaCursor;
import gg.mylittleplanet.morphia.query.Sort;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.mongo.MongoDataMapManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for PlanetData entities using Morphia.
 */
public class PlanetDataManager extends MongoDataMapManager<UUID, PlanetData> {

    public PlanetDataManager(
            @NotNull MLPSkyblock plugin,
            @NotNull Datastore datastore
    ) {
        super(
                CacheBuilder.newBuilder()
                        .expireAfterAccess(Duration.ofMinutes(5))
                        .removalListener(listener -> {
                            // When a planet is removed from the cache, save it to the database
                            if (listener.wasEvicted() && listener.getValue() instanceof PlanetData data) {
                                plugin.getTaskScheduler().schedule(Tasks.async(plugin, ctx -> {
                                    final PlanetDataManager manager = plugin.getPlanetDataManager();
                                    manager.saveValue(data);
                                }));
                            }
                        })
                        .build(),
                plugin,
                datastore,
                PlanetData.class,
                uuid -> uuid // UUID is already the Morphia @Id
        );
    }

    @Override
    protected @NotNull UUID extractKeyFromValue(@NotNull PlanetData value) {
        return value.getPlanetId();
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {
        INSTANCE.getTaskScheduler().schedule(
                Tasks.timerAsync(INSTANCE, 600, 600, ctx ->
                        this.getValues().forEach(this::saveValue)
                )
        );
    }

    /**
     * Retrieves all planets that involve a specific player. The player is either a member or the owner of the planet.
     *
     * @param playerId The UUID of the player to check.
     * @return A set of PlanetData objects that involve the specified player.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull PlanetData> getLoadedPlanetsInvolvingPlayer(@NotNull UUID playerId) {
        return this.getValues().stream()
                .filter(planet -> planet.getMembersUUIDs(true).contains(playerId))
                .collect(Collectors.toUnmodifiableSet());
    }

    public @NotNull List<@NotNull PlanetData> getPlanetLeaderboard() {
        try (MorphiaCursor<PlanetData> iterator = this.getDatastore().find(
                PlanetData.class,
                new FindOptions()
                        .projection()
                        .include("points")
                        .sort(Sort.descending("points.totalPoints"))).iterator()) {
            return iterator.toList();
        }
    }
}