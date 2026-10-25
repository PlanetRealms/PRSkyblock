package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardHologramConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramLinesManager.TopEntry;
import com.planetrealms.toolkit.utils.LocationDataParser;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.holoeasy.hologram.Hologram;
import org.holoeasy.line.InteractionLine;
import org.holoeasy.line.Line;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologram extends Hologram {
    private static final Pattern RANK_PLACEHOLDER = Pattern.compile("<(top|name|value)_([1-9][0-9]{0,2})>");

    @Getter
    private final @NotNull LeaderboardHologramData hologramData;
    @Getter
    private final @NotNull LeaderboardHologramType type;
    @Getter
    private final @NotNull List<@NotNull String> pages;
    private final @NotNull LeaderboardHologramConfig config;

    private final Map<UUID, Integer> playerPages = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastPageClicks = new ConcurrentHashMap<>();

    public LeaderboardHologram(@NotNull LeaderboardHologramData data) {
        super(INSTANCE.getHoloEasy(), LocationDataParser.toBukkitLocation(data.locationData()));
        this.hologramData = data;
        this.type = data.leaderboardType();
        this.pages = this.type.getPages().stream().map(Enum::name).toList();
        this.config = LeaderboardConfig.getHologram(this.type);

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
        double offset = 0.0;
        for (String text : this.config.lines()) {
            this.displayTextLine(player -> this.formatLine(text, player)).yOffset(offset);
            offset -= this.config.lineSpacing();
        }

        if (this.pages.size() > 1) {
            final int count = this.config.lines().size();
            final double height = count * this.config.lineSpacing() + 0.5;
            final double center = -((count - 1) * this.config.lineSpacing()) / 2.0;
            this.interactionLine().yOffset(center)
                    .width((float) this.config.clickWidth()).height((float) height);
        }
    }

    private @NotNull String formatLine(@NotNull String text, @NotNull Player player) {
        final String leaderboardName = this.getCurrentLeaderboardName(player);
        final LeaderboardHologramLinesManager linesManager = INSTANCE.getLeaderboardHologramManager().getLinesManager();

        final Matcher matcher = RANK_PLACEHOLDER.matcher(text);
        final StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            final int place = Integer.parseInt(matcher.group(2));
            final TopEntry entry = linesManager.getEntry(leaderboardName, place);

            final String replacement = switch (matcher.group(1)) {
                case "top" -> entry == null
                        ? this.config.noEntry().replace("<place>", String.valueOf(place))
                        : formatEntry(this.config.entry(), place, entry.name(), entry.value());
                case "name" -> entry == null ? "" : entry.name();
                case "value" -> entry == null ? "" : entry.value();
                default -> "";
            };
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        final int pageIndex = this.getPageIndex(player);
        String formatted = result.toString();
        if (formatted.contains("<personal>"))
            formatted = formatted.replace("<personal>", this.getPersonalLine(player));

        formatted = formatted
                .replace("<hologram_id>", this.hologramData.id())
                .replace("<leaderboard_type>", leaderboardName)
                .replace("<page_number>", String.valueOf(pageIndex + 1))
                .replace("<total_pages>", String.valueOf(this.pages.size()))
                .replace("<next_page>", this.getPageName((pageIndex + 1) % this.pages.size()))
                .replace("<page>", this.getPageName(pageIndex));

        return ColorUtils.toColoredLegacy(formatted);
    }

    private @NotNull String getPersonalLine(@NotNull Player player) {
        final String leaderboardName = this.getCurrentLeaderboardName(player);
        final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(leaderboardName);
        if (leaderboard == null) return this.config.personalUnranked();

        final LeaderboardEntry entry = leaderboard.getEntry(player);
        if (entry == null) return this.config.personalUnranked();

        final int place = leaderboard.getIndex(entry) + 1;
        if (place <= 0) return this.config.personalUnranked();

        final LeaderboardType type = this.type.getPages().get(this.getPageIndex(player));
        return formatEntry(
                this.config.personalEntry(),
                place,
                INSTANCE.getPlayerManager().getPlayerNameByIdSafe(entry.getUniqueId()),
                LeaderboardHologramLinesManager.getValue(type, entry)
        );
    }

    private @NotNull String getPageName(int pageIndex) {
        final String page = this.pages.get(pageIndex);
        if (this.type == LeaderboardHologramType.PLANET)
            return LeaderboardConfig.Planet.PAGE_NAMES.get().get(page);

        return this.type == LeaderboardHologramType.PLAYER_MONEY ? "Money" : "Playtime";
    }

    private static @NotNull String formatEntry(@NotNull String template, int place, @NotNull String name, @NotNull String value) {
        return template
                .replace("<place>", String.valueOf(place))
                .replace("<entry>", name)
                .replace("<points>", value)
                .replace("<playtime>", value)
                .replace("<value>", value);
    }
}
