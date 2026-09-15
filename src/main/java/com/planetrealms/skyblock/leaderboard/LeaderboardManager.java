package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.protocol.DebugSourceImpl;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardType;
import com.planetrealms.skyblock.leaderboard.impl.CustomLeaderboard;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardManager extends DataMapManager<String, AbstractLeaderboard> {

    public void loadAction() {
        for (LeaderboardType type : LeaderboardType.values())
            this.add(type.name(), type.getLeaderboard());

        for (CustomLeaderboardType leaderboardType : INSTANCE.getCustomLeaderboardTypeManager().getValues()) {
            final AbstractLeaderboard leaderboard = new CustomLeaderboard(leaderboardType);
            this.add(leaderboardType.getLeaderboardType(), leaderboard);
        }

        this.getValues().forEach(AbstractLeaderboard::reload);
    }

    public void reload() {
        this.getValues().forEach(AbstractLeaderboard::reload);
        INSTANCE.getLeaderboardHologramManager().reload();
    }

    public @Nullable AbstractLeaderboard getLeaderboard(@NotNull LeaderboardType leaderboardType) {
        return this.get(leaderboardType.name());
    }

    public @Nullable AbstractLeaderboard getLeaderboard(@NotNull String leaderboardType) {
        try {
            LeaderboardType type = LeaderboardType.valueOf(leaderboardType.toUpperCase());
            return getLeaderboard(type);
        } catch (IllegalArgumentException ignored) {
            return this.get(leaderboardType);
        }
    }

    public @NotNull Collection<@NotNull String> getLeaderboardNames() {
        return this.getKeys();
    }

    public @NotNull Collection<@NotNull AbstractLeaderboard> getLeaderboards() {
        return this.getValues();
    }

    public void updateHolograms() {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.LEADERBOARDS,
                    "Updating leaderboard holograms"
            );
            INSTANCE.getLeaderboardHologramManager().updateHolograms();
        }));
    }
}
