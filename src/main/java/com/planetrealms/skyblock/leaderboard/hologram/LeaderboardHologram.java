package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.ComponentUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardView;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.text.WordUtils;
import com.planetrealms.toolkit.utils.LocationDataParser;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.Line;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologram extends Hologram {
    private static final int DISPLAYED_ENTRIES = 10;
    private static final double LINE_HEIGHT = 0.25;

    @Getter
    private final @NotNull LeaderboardHologramData hologramData;
    private final @NotNull LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
    private final @NotNull Map<@NotNull UUID, @NotNull Integer> playerPages = new ConcurrentHashMap<>();

    private double offset;

    public LeaderboardHologram(@NotNull LeaderboardHologramData data) {
        super(INSTANCE.getHoloEasy(), LocationDataParser.toBukkitLocation(data.locationData()));
        this.hologramData = data;
    }

    public void displayLines() {
        final LeaderboardView view = this.getView();
        final int headerLines = view.pages()
                .stream()
                .map(AbstractLeaderboard::getHologramHeader)
                .mapToInt(List::size)
                .max()
                .orElse(0);

        for (int lineIndex = 0; lineIndex < headerLines; lineIndex++) {
            final int finalLineIndex = lineIndex;
            this.createLine(player -> {
                final List<Component> headers = this.getCurrentLeaderboard(player).getHologramHeader();
                if (finalLineIndex >= headers.size())
                    return "";

                return ComponentUtils.toColoredLegacy(headers.get(finalLineIndex));
            });
        }

        for (int place = 1; place <= DISPLAYED_ENTRIES; place++) {
            final int finalPlace = place;
            this.createLine(player -> {
                final AbstractLeaderboard leaderboard = this.getCurrentLeaderboard(player);
                final LeaderboardEntry entry = leaderboard.getRankedEntry(finalPlace - 1);

                return entry == null
                        ? leaderboard.getNoHologramEntry(finalPlace)
                        : leaderboard.getHologramEntry(entry, finalPlace);
            });
        }

        this.createLine(player -> {
            final AbstractLeaderboard leaderboard = this.getCurrentLeaderboard(player);
            final LeaderboardEntry ownEntry = leaderboard.getEntry(player);
            if (ownEntry == null)
                return "";

            final int ownIndex = leaderboard.getIndex(ownEntry);
            if (ownIndex == -1)
                return "";

            return leaderboard.getHologramEntry(ownEntry, ownIndex + 1);
        });

        if (view.getPageCount() > 1) {
            this.createLine(this::getNavigationLine);

            // One interaction entity covers the board. The selected page lives
            // per player, so using it never changes what another player sees.
            final double bottomOffset = this.offset + LINE_HEIGHT;
            final float height = (float) Math.abs(this.offset);
            this.interactionLine()
                    .width(4.0f)
                    .height(height)
                    .yOffset(bottomOffset);
        }
    }

    public void nextPage(@NotNull Player player) {
        final LeaderboardView view = this.getView();
        if (view.getPageCount() <= 1)
            return;

        final int current = this.getPageIndex(player, view);
        this.playerPages.put(player.getUniqueId(), view.getNextPageIndex(current));
        this.update(player);
    }

    public void previousPage(@NotNull Player player) {
        final LeaderboardView view = this.getView();
        if (view.getPageCount() <= 1)
            return;

        final int current = this.getPageIndex(player, view);
        this.playerPages.put(player.getUniqueId(), view.getPreviousPageIndex(current));
        this.update(player);
    }

    public void clearPage(@NotNull UUID playerId) {
        this.playerPages.remove(playerId);
    }

    public void update() {
        this.getLines().forEach(Line::updateAll);
    }

    private void update(@NotNull Player player) {
        for (Line<?> line : this.getLines()) {
            if (line.getType() == Line.Type.INTERACTION_LINE)
                continue;

            line.update(player);
        }
    }

    private @NotNull LeaderboardView getView() {
        return this.leaderboardManager.getRequiredLeaderboardView(this.hologramData.leaderboardType());
    }

    private @NotNull AbstractLeaderboard getCurrentLeaderboard(@NotNull Player player) {
        final LeaderboardView view = this.getView();
        return view.getPage(this.getPageIndex(player, view));
    }

    private int getPageIndex(@NotNull Player player, @NotNull LeaderboardView view) {
        return Math.floorMod(
                this.playerPages.getOrDefault(player.getUniqueId(), 0),
                view.getPageCount()
        );
    }

    private @NotNull String getNavigationLine(@NotNull Player player) {
        final LeaderboardView view = this.getView();
        final int pageIndex = this.getPageIndex(player, view);
        final AbstractLeaderboard leaderboard = view.getPage(pageIndex);
        final String pageName = WordUtils.capitalizeFully(
                leaderboard.getLeaderboardName()
                        .replace("PLANET_", "")
                        .replace("PLAYER_", "")
                        .replace("_", " ")
        );

        return ColorUtils.toColoredLegacy(
                LeaderboardConfig.Hologram.NAVIGATION.get()
                        .replace("<page>", pageName)
                        .replace("<page_number>", String.valueOf(pageIndex + 1))
                        .replace("<page_count>", String.valueOf(view.getPageCount()))
        );
    }

    private void createLine(@NotNull Function<@NotNull Player, @NotNull String> text) {
        this.displayTextLine(text).yOffset(this.offset);
        this.offset -= LINE_HEIGHT;
    }
}
