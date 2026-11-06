package com.planetrealms.skyblock.season;

import com.google.common.cache.CacheBuilder;
import com.planetrealms.commons.mongo.MongoDataMapManager;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.season.info.SeasonInfo;
import com.planetrealms.skyblock.season.info.SeasonInfoManager;
import com.planetrealms.skyblock.season.remote.communication.SeasonEndNotification;
import com.planetrealms.skyblock.season.remote.communication.SeasonStartNotification;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class GlobalSeasonManager extends MongoDataMapManager<Integer, GlobalSeasonData> {

    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final SeasonInfoManager seasonInfoManager = INSTANCE.getSeasonInfoManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    @Getter
    @Setter
    private boolean switchingSeasons;

    public GlobalSeasonManager(@NotNull Datastore datastore) {
        super(CacheBuilder.newBuilder().build(),
                datastore,
                GlobalSeasonData.class,
                seasonId -> seasonId
        );
    }

    public int getCurrentSeason() {
        return this.getMap().size() + 1;
    }

    public @NotNull SeasonInfo getSeasonInfo() {
        return Objects.requireNonNull(this.seasonInfoManager.get(this.getCurrentSeason()));
    }

    /**
     * Ends the current season.
     *
     * @return Whether season end was successful.
     */
    public boolean endCurrentSeason() {
        final int currentSeason = this.getCurrentSeason();
        final int newSeason = currentSeason + 1;
        final SeasonInfo info = this.seasonInfoManager.get(newSeason);
        if (info == null) return false;

        final GlobalSeasonData seasonData = new GlobalSeasonData(currentSeason, System.currentTimeMillis());
        this.add(currentSeason, seasonData);
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> this.saveValue(seasonData)));

        this.switchingSeasons = true;

        final BackendCommunicator communicator = INSTANCE.getCommunicator();
        communicator.broadcast(new SeasonEndNotification(seasonData));

        // this kick is delayed so the remote servers don't pick up the kicked players
        this.taskScheduler.schedule(Tasks.later(INSTANCE, 20, ctx ->
                Bukkit.getOnlinePlayers().forEach(player ->
                        INSTANCE.getPluginMessagingChannel().kickPlayer(
                                player,
                                player.getName(),
                                ColorUtils.color(PRMessages.SEASON_END_KICK.get())
                        )
                )
        ));

        final long ticks = 15 * 20; // 15 seconds
        this.taskScheduler.schedule(Tasks.laterAsync(INSTANCE, ticks, ctx -> { // wait so servers have time to save their data
            for (PlanetData data : this.planetDataManager.getAllPlanets()) {
                data.setNewSeason(currentSeason);
                this.planetDataManager.saveValue(data);
            }

            this.switchingSeasons = false;
            communicator.broadcast(new SeasonStartNotification());
        }));

        return true;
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
        throw new UnsupportedOperationException("Seasons cannot be saved with this method.");
    }
}
