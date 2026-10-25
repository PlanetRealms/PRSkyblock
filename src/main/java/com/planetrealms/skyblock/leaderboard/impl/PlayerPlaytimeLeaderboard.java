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
        return ColorUtils.color(LeaderboardConfig.PlayerPlaytime.HOLOGRAM_HEADER.get());
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return this.getHologramEntry(entry, place, LeaderboardConfig.PlayerPlaytime.HOLOGRAM_ENTRY.get());
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place, @NotNull String format) {
        final String playtime = TimeUtils.formatTime((long) entry.getValue() / 1000L);
        return ColorUtils.toColoredLegacy(
                format
                        .replace("<place>", String.valueOf(place))
                        .replace("<entry>", this.playerManager.getPlayerNameByIdSafe(entry.getUniqueId()))
                        .replace("<playtime>", playtime)
        );
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        return ColorUtils.toColoredLegacy(
                LeaderboardConfig.PlayerPlaytime.HOLOGRAM_NO_ENTRY.get()
                        .replace("<place>", String.valueOf(place))
        );
    }
}
