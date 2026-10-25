package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.toolkit.utils.LocationDataParser;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.Line;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologram extends Hologram {
    @Getter
    private final @NotNull LeaderboardHologramData hologramData;
    @Getter
    private final @Nullable LeaderboardHologramType type;
    @Getter
    private final @NotNull List<@NotNull String> pages;

    private double offset = 0.0;

    public LeaderboardHologram(@NotNull LeaderboardHologramData data) {
        super(INSTANCE.getHoloEasy(), LocationDataParser.toBukkitLocation(data.locationData()));
        this.hologramData = data;
        this.type = LeaderboardHologramType.fromName(data.leaderboardType());
        this.pages = this.type == null
                ? List.of(data.leaderboardType())
                : this.type.getPages().stream().map(Enum::name).toList();
    }

    public @NotNull String getCurrentLeaderboardName() {
        final int index = this.type == LeaderboardHologramType.PLANET
                ? INSTANCE.getLeaderboardHologramManager().getPlanetPage()
                : 0;

        return this.pages.get(index);
    }

    public void update() {
        this.getLines().forEach(Line::updateAll);
    }

    public void updatePageLines() {
        if (this.type != LeaderboardHologramType.PLANET) return;

        // The first two lines are the current page and the countdown.
        // Avoid resending every leaderboard entry to every viewer each second.
        this.getLines().get(0).updateAll();
        this.getLines().get(1).updateAll();
    }

    public void displayLines() {
        final LeaderboardHologramLinesManager linesManager = INSTANCE.getLeaderboardHologramManager().getLinesManager();

        // HoloEasy lines are allocated once. Every page shares the same lines, only their text changes.
        final int maxLines = this.pages.stream()
                .mapToInt(page -> linesManager.getLines(page).size())
                .max()
                .orElse(0);

        if (this.type == LeaderboardHologramType.PLANET) {
            this.createLine(player -> INSTANCE.getLeaderboardHologramManager().getCurrentPageLine());
            this.createLine(player -> INSTANCE.getLeaderboardHologramManager().getNextPageLine());
        }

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
