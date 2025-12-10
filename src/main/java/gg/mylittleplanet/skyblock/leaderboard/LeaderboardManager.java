package gg.mylittleplanet.skyblock.leaderboard;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.leaderboard.custom.CustomLeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.impl.CustomLeaderboard;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class LeaderboardManager extends DataMapManager<String, AbstractLeaderboard> {

    /**
     * Loads all built-in leaderboards and the custom leaderboards.
     */
    public void loadAction() {
        for (LeaderboardType type : LeaderboardType.values())
            this.add(type.name(), type.getLeaderboard());

        for (CustomLeaderboardType leaderboardType : INSTANCE.getCustomLeaderboardTypeManager().getValues()) {
            final AbstractLeaderboard leaderboard = new CustomLeaderboard(leaderboardType);
            this.add(leaderboardType.getLeaderboardType(), leaderboard);
        }

        this.getValues().forEach(AbstractLeaderboard::reload);
    }

    /**
     * Reloads all leaderboards and holograms.
     */
    public void reload() {
        this.getValues().forEach(AbstractLeaderboard::reload);
        INSTANCE.getLeaderboardHologramManager().reload();
    }

    /**
     * Get a hologram by string.
     * @param leaderboardType Leaderboard name
     * @return Leaderboard object
     */
    public @Nullable AbstractLeaderboard getLeaderboard(@NotNull String leaderboardType) {
        return this.get(leaderboardType);
    }

    /**
     * Get a collection of all leaderboard names.
     * @return Collection of all leaderboard names.
     */
    public @NotNull Collection<@NotNull String> getLeaderboardNames() {
        return this.getKeys();
    }

    /**
     * Get all currently loaded leaderboards.
     * @return Currently loaded leaderboards.
     */
    public @NotNull Collection<@NotNull AbstractLeaderboard> getLeaderboards() {
        return this.getValues();
    }

    /**
     * Update the holograms.
     */
    public void updateHolograms() {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                INSTANCE.getLeaderboardHologramManager().updateHolograms()
        ));
    }
}
