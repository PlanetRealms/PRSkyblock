package gg.mylittleplanet.skyblock.planet.data;

import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.mongo.MongoDataMapManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.time.Duration;
import java.util.*;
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

    @Override
    public @NotNull PlanetData getOrThrow(@NotNull UUID key) {
        final PlanetData data = this.get(key);
        if (data == null)
            throw new NoSuchElementException("PlanetData not found for key: " + key);
        return data;
    }
}