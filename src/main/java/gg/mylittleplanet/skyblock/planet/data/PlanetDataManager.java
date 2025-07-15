package gg.mylittleplanet.skyblock.planet.data;

import com.google.common.cache.CacheBuilder;
import com.mongodb.client.model.Projections;
import dev.morphia.Datastore;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.database.MongoDataMapManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bson.Document;
import org.bson.types.Binary;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.nio.ByteBuffer;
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
                        .expireAfterWrite(Duration.ofMinutes(5))
                        .build(),
                plugin,
                datastore,
                PlanetData.class,
                uuid -> uuid // UUID is already the Morphia @Id
        );
    }

    @Override
    protected UUID extractKeyFromValue(PlanetData value) {
        return value.getPlanetId();
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {
        INSTANCE.getTaskScheduler().schedule(
                Tasks.timerAsync(INSTANCE, 600, 600, ctx ->
                        saveAction.run()
                )
        );
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetData> getPlanetsInvolvingPlayer(@NotNull UUID playerId) {
        return this.getValues().stream()
                .filter(planet -> planet.getPlanetId().equals(playerId) || planet.getMembers().contains(playerId))
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Gets or creates a Planet for the given UUID.
     * This method properly uses loadPartial to efficiently load a planet from the database
     * only when needed, instead of loading all planets or relying on a potentially incomplete cache.
     *
     * @param uuid The planet UUID
     * @return The existing planet data instance, or null if not found
     */
    @Override
    public @Nullable PlanetData get(@NotNull UUID uuid) {
        // First check if we already have this planet in memory
        PlanetData planetData = super.get(uuid);

        // If not in memory, try to load it from the database
        if (planetData == null) {
            Map<UUID, PlanetData> loaded = this.loadPartial(Collections.singleton(uuid));
            planetData = loaded.get(uuid);

            if (planetData != null) {
                // Add to our in-memory map if loaded from database
                // will be automatically saved to db in the next save cycle
                this.add(uuid, planetData);
            }
        }

        return planetData;
    }

    /**
     * Saves a specific planet's data immediately.
     *
     * @param planetData The planet to save
     * @return true if save was successful
     */
    public boolean savePlanet(@NotNull PlanetData planetData) {
        try {
            this.getDatastore().save(planetData);
            return true;
        } catch (Exception e) {
            this.getPlugin().getLogger().severe("Failed to save planet data " + planetData.getPlanetId() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Extracts a specific field from all planets in the database.
     * <p>
     * This creates a map of UUID to the requested field value.
     *
     * @param fieldName The name of the field to extract
     * @param <T>       The type of the field value
     * @return A map of planet UUIDs to their field values
     */
    @Unmodifiable
    public <T> Map<UUID, @Nullable T> extractValueFromDB(@NotNull String fieldName, @NotNull Class<T> fieldType) {
        final Map<UUID, T> result = new HashMap<>();

        try {
            String collectionName = this.getDatastore().getCollection(PlanetData.class).getNamespace().getCollectionName();
            List<Document> documents = this.getDatastore().getDatabase()
                    .getCollection(collectionName)
                    .find()
                    .projection(Projections.include("_id", fieldName))
                    .into(new ArrayList<>());

            for (Document doc : documents) {
                UUID uuid;
                Object id = doc.get("_id");

                if (id instanceof Binary binary) {
                    // Handle UUIDs stored as Binary (standard representation in MongoDB)
                    ByteBuffer bb = ByteBuffer.wrap(binary.getData());
                    uuid = new UUID(bb.getLong(), bb.getLong());
                } else {
                    // Handle UUIDs stored as Strings (less efficient, but possible)
                    uuid = UUID.fromString(id.toString());
                }

                T value = doc.get(fieldName, fieldType);

                result.put(uuid, value);
            }
            return result;
        } catch (Exception e) {
            this.getPlugin().getLogger().severe("Failed to extract field '" + fieldName +
                    "' from database: " + e.getMessage());
            return Collections.emptyMap();
        }
    }
}