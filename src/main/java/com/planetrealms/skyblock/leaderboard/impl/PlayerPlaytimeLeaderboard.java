package com.planetrealms.skyblock.leaderboard.impl;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerPlaytimeLeaderboard extends AbstractLeaderboard {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public @NotNull String getLeaderboardName() {
        return "PLAYER_PLAYTIME";
    }

    @Override
    public void loadAction() {
        for (PRPlayer player : this.playerManager.getPlayerPlaytimeLeaderboard())
            this.addEntry(LeaderboardEntry.forPlayerPlaytime(player));
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        return prPlayer == null ? null : LeaderboardEntry.forPlayerPlaytime(prPlayer);
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        final List<String> configured = LeaderboardConfig.PlayerPlaytime.HOLOGRAM_HEADER.get();
        return ColorUtils.color(configured != null
                ? configured
                : List.of("<gold><bold>Top Players</bold> <gray><italic>(Playtime)", ""));
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return this.getHologramEntry(entry, place, null);
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place, @Nullable String format) {
        final String playtime = TimeUtils.formatTime((long) entry.getValue() / 1000L);
        final String configured = format == null ? LeaderboardConfig.PlayerPlaytime.HOLOGRAM_ENTRY.get() : format;
        return ColorUtils.toColoredLegacy(
                (configured != null ? configured : "<gray>#<place>. <yellow><entry>: <gold><playtime>")
                        .replace("<place>", String.valueOf(place))
                        .replace("<entry>", this.playerManager.getPlayerNameByIdSafe(entry.getUniqueId()))
                        .replace("<playtime>", playtime)
        );
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        final String configured = LeaderboardConfig.PlayerPlaytime.HOLOGRAM_NO_ENTRY.get();
        return ColorUtils.toColoredLegacy(
                (configured != null ? configured : "<dark_gray>#<place>. ------")
                        .replace("<place>", String.valueOf(place))
        );
    }
}
