package gg.mylittleplanet.skyblock.planet.advertisement;

import gg.mylittleplanet.commons.mongo.MongoDataManager;
import gg.mylittleplanet.morphia.Datastore;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PlanetAdvertisementManager extends MongoDataManager<PlanetAdvertisementEntry> {

    public PlanetAdvertisementManager(@NotNull Datastore datastore) {
        super(
                datastore,
                PlanetAdvertisementEntry.class
        );
    }

    public void replace(@NotNull List<@NotNull PlanetAdvertisementEntry> entries) {
        this.clear();
        this.addAll(entries);
    }

    @Override
    public void scheduleSaving(@NotNull Runnable runnable) {

    }
}
