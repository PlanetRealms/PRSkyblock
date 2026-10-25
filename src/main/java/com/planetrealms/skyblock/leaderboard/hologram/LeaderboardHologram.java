package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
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
    @Getter
    private final @NotNull LeaderboardHologramType type;

    private double offset = 0.0;

    public LeaderboardHologram(@NotNull LeaderboardHologramData data) {
        super(INSTANCE.getHoloEasy(), LocationDataParser.toBukkitLocation(data.locationData()));
        this.hologramData = data;
        this.type = java.util.Objects.requireNonNull(LeaderboardHologramType.fromName(data.leaderboardType()));
    }

    public @NotNull String getCurrentLeaderboardName() {
        final List<LeaderboardType> pages = this.type.getPages();
        final int index = this.type == LeaderboardHologramType.PLANET
                ? INSTANCE.getLeaderboardHologramManager().getPlanetPage()
                : 0;

        return pages.get(index).name();
    }

    public void update() {
        this.getLines().forEach(Line::updateAll);
    }

    public void displayLines() {
        final LeaderboardHologramLinesManager linesManager = INSTANCE.getLeaderboardHologramManager().getLinesManager();

        // HoloEasy lines are allocated once. Every page shares the same lines, only their text changes.
        final int maxLines = this.type.getPages().stream()
                .mapToInt(page -> linesManager.getLines(page.name()).size())
                .max()
                .orElse(0);

        for (int index = 0; index < maxLines; index++) {
            final int lineIndex = index;
            this.createLine(player -> {
                final List<String> lines = linesManager.getLines(this.getCurrentLeaderboardName());
                return lineIndex < lines.size() ? lines.get(lineIndex) : "";
            });
        }

        this.createLine(player -> {
            final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager()
                    .getLeaderboard(this.getCurrentLeaderboardName());
            if (leaderboard == null) return "";

            final LeaderboardEntry entry = leaderboard.getEntry(player);
            if (entry == null) return "";

            final int place = leaderboard.getIndex(entry) + 1;
            return place > 0 ? leaderboard.getHologramEntry(entry, place) : "";
        });
    }

    private void createLine(@NotNull Function<Player, String> text) {
        this.displayTextLine(text).yOffset(this.offset);
        this.offset -= 0.25;
    }
}
