package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.commons.utils.ComponentUtils;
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

    private double offset = 0.0;

    public LeaderboardHologram(@NotNull LeaderboardHologramData data) {
        super(INSTANCE.getHoloEasy(), LocationDataParser.toBukkitLocation(data.locationData()));
        this.hologramData = data;
        this.displayLines();
    }

    public void update() {
        this.getLines().forEach(Line::updateAll);
    }

    public void displayLines() {
        final String leaderboardName = this.hologramData.leaderboardType();
        final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(leaderboardName);

        if (leaderboard == null) return;

        // Display Header
        final var headerComponents = leaderboard.getHologramHeader();
        for (int i = 0; i < headerComponents.size(); i++) {
            int lineIdx = i;
            this.createLine(player -> {
                final AbstractLeaderboard lb = this.leaderboardManager.getLeaderboard(leaderboardName);
                if (lb == null) return "";
                final var headers = lb.getHologramHeader();
                return lineIdx < headers.size() ? ComponentUtils.toColoredLegacy(headers.get(lineIdx)) : "";
            });
        }

        // Display Top 10 Entries
        for (int place = 1; place <= 10; place++) {
            int rank = place;
            this.createLine(player -> {
                final AbstractLeaderboard lb = this.leaderboardManager.getLeaderboard(leaderboardName);
                if (lb == null) return "";
                final List<LeaderboardEntry> entries = lb.getEntries();
                if (entries.size() >= rank) {
                    final LeaderboardEntry entry = entries.get(rank - 1);
                    return lb.getHologramEntry(entry, rank);
                } else {
                    return lb.getNoHologramEntry(rank);
                }
            });
        }

        // Display Player's Own Rank
        this.createLine(player -> {
            final AbstractLeaderboard lb = this.leaderboardManager.getLeaderboard(leaderboardName);
            if (lb == null) return "";

            final LeaderboardEntry leaderboardEntry = lb.getEntry(player);
            if (leaderboardEntry == null) return "";

            int ownPlace = lb.getIndex(leaderboardEntry) + 1;
            return lb.getHologramEntry(leaderboardEntry, ownPlace);
        });
    }

    private void createLine(@NotNull Function<Player, String> text) {
        this.displayTextLine(text).yOffset(this.offset);
        this.offset -= 0.25;
    }
}
