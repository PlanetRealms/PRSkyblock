package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.toolkit.utils.LocationDataParser;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.Line;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Function;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologram extends Hologram {
    @Getter
    private final @NotNull LeaderboardHologramData hologramData;
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
    private final LeaderboardHologramManager leaderboardHologramManager = INSTANCE.getLeaderboardHologramManager();

    private double offset = 0.0;

    public LeaderboardHologram(@NotNull LeaderboardHologramData data) {
        super(INSTANCE.getHoloEasy(), LocationDataParser.toBukkitLocation(data.locationData()));
        this.hologramData = data;
    }

    public void update() {
        this.getLines().forEach(Line::updateAll);
    }

    public void displayLines() {
        final @NotNull String leaderboardType = this.hologramData.leaderboardType();
        final LeaderboardHologramLinesManager linesManager = this.leaderboardHologramManager.getLinesManager();
        
        final List<String> lines = linesManager.getLines(leaderboardType);
        for (int i = 0; i < lines.size(); i++) {
            int finalI = i;
            this.createLine(player -> lines.get(finalI));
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
