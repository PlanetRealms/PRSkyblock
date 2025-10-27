package gg.mylittleplanet.skyblock.leaderboard.hologram;

import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.Line;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.Function;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class LeaderboardHologram extends Hologram {
    @Getter
    private final @NotNull LeaderboardHologramData hologramData;
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();

    private double offset = 0.0;

    @Override
    public @NotNull UUID getId() {
        return super.getId();
    }

    public LeaderboardHologram(@NotNull LeaderboardHologramData data) {
        super(INSTANCE.getHoloEasy(), data.locationData().toBukkitLocation());
        this.hologramData = data;
        this.displayLines();
    }

    public void update() {
        this.getLines().forEach(Line::updateAll);
    }

    public void displayLines() {
        final @NotNull LeaderboardType leaderboardType = this.hologramData.leaderboardType();
        final LeaderboardHologramLinesManager linesManager = INSTANCE.getLeaderboardHologramManager().getLinesManager();
        for (int i = 0; i < linesManager.get(leaderboardType).size(); i++) {
            int finalI = i;
            this.createLine(player -> linesManager.get(leaderboardType).get(finalI));
        }

        this.createLine(player -> {
            final AbstractLeaderboard leaderboard = leaderboardType.getLeaderboard();

            final LeaderboardEntry leaderboardEntry = leaderboard.getEntry(player);
            if (leaderboardEntry == null) return "";

            int ownPlace = this.leaderboardManager.getIndex(leaderboardType, leaderboardEntry) + 1;
            return leaderboard.getHologramEntry(leaderboardEntry, ownPlace);
        });
    }

    private void createLine(@NotNull Function<Player, String> text)  {
        this.displayTextLine(text).yOffset(this.offset);
        this.offset -= 0.25;
    }
}
