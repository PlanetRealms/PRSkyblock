package gg.mylittleplanet.skyblock.leaderboard.hologram;

import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.entry.LeaderboardEntry;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.Line;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class LeaderboardHologram extends Hologram {
    @Getter
    private final @NotNull LeaderboardHologramData hologramData;
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
    private final LeaderboardHologramManager leaderboardHologramManager = INSTANCE.getLeaderboardHologramManager();

    private double offset = 0.0;

    public LeaderboardHologram(@NotNull LeaderboardHologramData data) {
        super(INSTANCE.getHoloEasy(), data.locationData().toBukkitLocation());
        this.hologramData = data;
        this.displayLines();
    }

    /**
     * Update all hologram lines.
     */
    public void update() {
        this.getLines().forEach(Line::updateAll);
    }

    /**
     * Create the lines for the leaderboard.
     * Meant for internal use.
     */
    public void displayLines() {
        final @NotNull String leaderboardType = this.hologramData.leaderboardType();
        final LeaderboardHologramLinesManager linesManager = this.leaderboardHologramManager.getLinesManager();
        for (int i = 0; i < linesManager.get(leaderboardType).size(); i++) {
            int finalI = i;
            this.createLine(player -> linesManager.get(leaderboardType).get(finalI));
        }

        final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(leaderboardType);
        if (leaderboard == null) return;

        this.createLine(player -> {
            final LeaderboardEntry leaderboardEntry = leaderboard.getEntry(player);
            if (leaderboardEntry == null) return "";

            int ownPlace = leaderboard.getIndex(leaderboardEntry) + 1;
            return leaderboard.getHologramEntry(leaderboardEntry, ownPlace);
        });
    }

    private void createLine(@NotNull Function<Player, String> text)  {
        this.displayTextLine(text).yOffset(this.offset);
        this.offset -= 0.25;
    }
}
