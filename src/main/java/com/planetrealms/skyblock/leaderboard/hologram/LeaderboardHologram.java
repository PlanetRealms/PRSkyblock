package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.toolkit.utils.LocationDataParser;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.InteractionLine;
import org.holoeasy.line.Line;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologram extends Hologram {
    @Getter
    private final @NotNull LeaderboardHologramData hologramData;
    @Getter
    private final @Nullable LeaderboardHologramType type;
    @Getter
    private final @NotNull List<@NotNull String> pages;

    private final Map<UUID, Integer> playerPages = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastPageClicks = new ConcurrentHashMap<>();
    private double offset = 0.0;

    public LeaderboardHologram(@NotNull LeaderboardHologramData data) {
        super(INSTANCE.getHoloEasy(), LocationDataParser.toBukkitLocation(data.locationData()));
        this.hologramData = data;
        this.type = LeaderboardHologramType.fromName(data.leaderboardType());
        this.pages = this.type == null
                ? List.of(data.leaderboardType())
                : this.type.getPages().stream().map(Enum::name).toList();

        // Never retain page selections for players who have left the hologram's viewing range.
        this.getPvt().setHideEvent(player -> this.clearPlayer(player.getUniqueId()));
    }

    public void clearPlayer(@NotNull UUID playerId) {
        this.playerPages.remove(playerId);
        this.lastPageClicks.remove(playerId);
    }

    public int getPageIndex(@NotNull Player player) {
        return this.playerPages.getOrDefault(player.getUniqueId(), 0);
    }

    public @NotNull String getCurrentLeaderboardName(@NotNull Player player) {
        return this.pages.get(this.getPageIndex(player));
    }

    public void nextPage(@NotNull Player player) {
        if (this.pages.size() <= 1 || !this.isShownFor(player)) return;

        // Some clients send INTERACT and INTERACT_AT for a single right-click.
        final long now = System.nanoTime();
        final Long previous = this.lastPageClicks.put(player.getUniqueId(), now);
        if (previous != null && now - previous < 200_000_000L) return;

        this.playerPages.compute(player.getUniqueId(), (id, page) ->
                (page == null ? 1 : page + 1) % this.pages.size()
        );
        this.update(player);
    }

    public void update(@NotNull Player player) {
        if (!this.isShownFor(player)) return;

        for (Line<?> line : this.getLines()) {
            if (!(line instanceof InteractionLine))
                line.update(player);
        }
    }

    public void updateLeaderboard(@NotNull String leaderboardName) {
        for (Player player : this.getPvt().getSeeingPlayers()) {
            if (this.getCurrentLeaderboardName(player).equals(leaderboardName))
                this.update(player);
        }
    }

    public void displayLines() {
        final LeaderboardHologramLinesManager linesManager = INSTANCE.getLeaderboardHologramManager().getLinesManager();

        // Allocate once for the largest page. HoloEasy resolves each text supplier per viewer.
        final int maxLines = this.pages.stream()
                .mapToInt(page -> linesManager.getLines(page).size())
                .max()
                .orElse(0);

        if (this.pages.size() > 1) {
            this.createLine(player -> {
                final String config = LeaderboardConfig.Planet.HOLOGRAM_PAGE_TITLE.get();
                final String format = config == null
                        ? "<yellow><bold><page></bold> <gray>(<page_number>/<total_pages>)" : config;
                final int index = this.getPageIndex(player);
                final LeaderboardType page = this.type.getPages().get(index);
                final String name = switch (page) {
                    case PLANET_TOTAL_POINTS -> "Total Points";
                    case PLANET_MINING -> "Mining";
                    case PLANET_FARMING -> "Farming";
                    case PLANET_SLAYING -> "Slaying";
                    case PLANET_FISHING -> "Fishing";
                    default -> page.name();
                };
                return ColorUtils.toColoredLegacy(format
                        .replace("<page>", name)
                        .replace("<page_number>", String.valueOf(index + 1))
                        .replace("<total_pages>", String.valueOf(this.pages.size())));
            });

            final String prompt = LeaderboardConfig.Planet.HOLOGRAM_CLICK_HINT.get();
            this.createLine(player -> ColorUtils.toColoredLegacy(
                    prompt == null ? "<aqua>Click to view the next leaderboard" : prompt
            ));
        }

        for (int index = 0; index < maxLines; index++) {
            final int lineIndex = index;
            this.createLine(player -> {
                final List<String> lines = linesManager.getLines(this.getCurrentLeaderboardName(player));
                return lineIndex < lines.size() ? lines.get(lineIndex) : "";
            });
        }

        this.createLine(player -> {
            final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager()
                    .getLeaderboard(this.getCurrentLeaderboardName(player));
            if (leaderboard == null) return "";

            final LeaderboardEntry entry = leaderboard.getEntry(player);
            if (entry == null) return "";

            final int place = leaderboard.getIndex(entry) + 1;
            return place > 0 ? leaderboard.getHologramEntry(entry, place) : "";
        });

        // Place the invisible hitbox at the bottom of the hologram, extending over its text.
        // Only multi-page holograms receive a click target.
        if (this.pages.size() > 1)
            this.interactionLine().yOffset(this.offset + 0.25)
                    .width(3.0f).height((float) (-this.offset + 0.5));
    }

    private void createLine(@NotNull Function<Player, String> text) {
        this.displayTextLine(text).yOffset(this.offset);
        this.offset -= 0.25;
    }
}
