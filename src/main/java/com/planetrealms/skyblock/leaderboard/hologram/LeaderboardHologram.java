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
    private final @NotNull LeaderboardHologramLayout layout;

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
        this.layout = LeaderboardHologramLayout.forType(this.type);

        // Reset each viewer's page when the hologram disappears for them.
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

        // Some Minecraft clients send multiple interaction packets for one click.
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

        // Reserve the same number of physical lines for all pages, even if their headers
        // have different lengths. Only the player-specific text is changed on click.
        final int maxHeaderLines = this.pages.stream()
                .mapToInt(page -> linesManager.getHeader(page).size())
                .max().orElse(0);

        for (String element : this.layout.lines()) {
            switch (element) {
                case "<header>" -> {
                    for (int index = 0; index < maxHeaderLines; index++) {
                        final int lineIndex = index;
                        this.createLine(player -> {
                            final List<String> header = linesManager.getHeader(this.getCurrentLeaderboardName(player));
                            return lineIndex < header.size() ? header.get(lineIndex) : "";
                        });
                    }
                }
                case "<entries>" -> {
                    for (int index = 0; index < this.layout.entryCount(); index++) {
                        final int lineIndex = index;
                        this.createLine(player -> linesManager.getRankLine(this.getCurrentLeaderboardName(player), lineIndex));
                    }
                }
                case "<personal>" -> this.createLine(this::getPersonalLine);
                default -> this.createLine(player -> this.formatLayoutLine(element, player));
            }
        }

        // HoloEasy cannot show a hologram with zero lines (e.g. a layout containing
        // only <entries> with entries-count: 0). Keep a harmless empty text line.
        if (this.getLines().isEmpty())
            this.createLine(player -> "");

        if (this.pages.size() > 1) {
            final int textLines = this.getLines().size();
            // Center the Interaction entity over all the rendered text rather than
            // placing its hitbox below the leaderboard.
            final double height = textLines * this.layout.lineSpacing() + 0.5;
            final double center = -((textLines - 1) * this.layout.lineSpacing()) / 2.0;
            this.interactionLine().yOffset(center)
                    .width((float) this.layout.clickWidth()).height((float) height);
        }
    }

    private @NotNull String getPersonalLine(@NotNull Player player) {
        final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager()
                .getLeaderboard(this.getCurrentLeaderboardName(player));
        if (leaderboard == null) return "";

        final LeaderboardEntry entry = leaderboard.getEntry(player);
        if (entry == null) return this.formatLayoutLine(this.layout.personalUnranked(), player);

        final int place = leaderboard.getIndex(entry) + 1;
        if (place <= 0) return this.formatLayoutLine(this.layout.personalUnranked(), player);

        return leaderboard.getHologramEntry(entry, place, this.layout.personalEntry());
    }

    private @NotNull String formatLayoutLine(@NotNull String template, @NotNull Player player) {
        final String raw;
        if ("<page-title>".equals(template)) {
            final String configured = LeaderboardConfig.Planet.HOLOGRAM_PAGE_TITLE.get();
            raw = configured == null ? "<yellow><bold><page></bold> <gray>(<page_number>/<total_pages>)" : configured;
        } else if ("<click-hint>".equals(template)) {
            final String configured = LeaderboardConfig.Planet.HOLOGRAM_CLICK_HINT.get();
            raw = configured == null ? "<aqua>Click to view the next leaderboard" : configured;
        } else {
            raw = template;
        }

        final int pageIndex = this.getPageIndex(player);
        final String page = this.getPageName(pageIndex);
        final String next = this.getPageName((pageIndex + 1) % this.pages.size());

        return ColorUtils.toColoredLegacy(raw
                .replace("<hologram_id>", this.hologramData.id())
                .replace("<leaderboard_type>", this.getCurrentLeaderboardName(player))
                .replace("<page_number>", String.valueOf(pageIndex + 1))
                .replace("<total_pages>", String.valueOf(this.pages.size()))
                .replace("<next_page>", next)
                .replace("<page>", page));
    }

    private @NotNull String getPageName(int pageIndex) {
        if (this.type != LeaderboardHologramType.PLANET)
            return this.pages.get(pageIndex);

        final LeaderboardType page = this.type.getPages().get(pageIndex);
        return switch (page) {
            case PLANET_TOTAL_POINTS -> "Total Points";
            case PLANET_MINING -> "Mining";
            case PLANET_FARMING -> "Farming";
            case PLANET_SLAYING -> "Slaying";
            case PLANET_FISHING -> "Fishing";
            default -> page.name();
        };
    }

    private void createLine(@NotNull Function<Player, String> text) {
        this.displayTextLine(text).yOffset(this.offset);
        this.offset -= this.layout.lineSpacing();
    }
}
