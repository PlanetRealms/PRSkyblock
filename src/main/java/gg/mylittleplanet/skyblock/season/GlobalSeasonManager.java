package gg.mylittleplanet.skyblock.season;

import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.season.SeasonalPlanetData;
import gg.mylittleplanet.toolkit.mongo.MongoDataMapManager;
import org.jetbrains.annotations.NotNull;

public class GlobalSeasonManager extends MongoDataMapManager<Integer, GlobalSeasonData> {

    private final PlanetDataManager planetDataManager = MLPSkyblock.INSTANCE.getPlanetDataManager();
    public GlobalSeasonManager(
            @NotNull MLPSkyblock plugin,
            @NotNull Datastore datastore) {
        super(CacheBuilder.newBuilder().build(),
                plugin,
                datastore,
                GlobalSeasonData.class,
                seasonId -> seasonId
        );
    }

    public int getCurrentSeason() {
        return this.getMap().size() + 1;
    }

    public void endCurrentSeason() {
        final int currentSeason = this.getCurrentSeason();

        this.planetDataManager.loadOffline();
        for (PlanetData data : this.planetDataManager.getValues()) {
            final PlanetPoints planetPoints = data.getPoints();

            data.getSeasonalData().put(currentSeason, new SeasonalPlanetData(planetPoints));
            data.setPoints(new PlanetPoints());
            this.planetDataManager.getModifiedKeys().add(data.getPlanetId());
        }

        final GlobalSeasonData seasonData = new GlobalSeasonData(currentSeason, System.currentTimeMillis());
        this.add(currentSeason, seasonData);

        this.planetDataManager.saveAction();
    }

    @Override
    public void scheduleSaving(@NotNull Runnable runnable) {

    }

    @Override
    protected @NotNull Integer extractKeyFromValue(@NotNull GlobalSeasonData globalSeasonData) {
        return globalSeasonData.getSeasonNumber();
    }

    @Override
    public boolean saveAction() {
        throw new UnsupportedOperationException("Auctions cannot be saved with this method.");
    }
}
