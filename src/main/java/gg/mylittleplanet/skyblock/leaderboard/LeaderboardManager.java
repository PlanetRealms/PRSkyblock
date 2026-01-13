package gg.mylittleplanet.skyblock.leaderboard;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.leaderboard.custom.CustomLeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.impl.CustomLeaderboard;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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

    public @Nullable AbstractLeaderboard getLeaderboard(@NotNull String leaderboardType) {
        return this.get(leaderboardType);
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
