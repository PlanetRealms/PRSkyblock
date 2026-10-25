package com.planetrealms.skyblock.leaderboard.impl;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@RequiredArgsConstructor
public class CustomLeaderboard extends AbstractLeaderboard {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final @NotNull CustomLeaderboardType customLeaderboardType;

    @Override
    public @NotNull String getLeaderboardName() {
        return this.customLeaderboardType.getLeaderboardType();
    }

    @Override
    public void loadAction() {
        for (PRPlayer player : this.playerManager.getPlayerLeaderboard()) {
            final LeaderboardEntry entry = LeaderboardEntry.forCustomLeaderboard(player, this.customLeaderboardType.getLeaderboardType());
            this.addEntry(entry);
        }
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (prPlayer == null) return null;

        return LeaderboardEntry.forCustomLeaderboard(prPlayer, this.customLeaderboardType.getLeaderboardType());
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        return ColorUtils.color(
                this.customLeaderboardType.getHologramHeader()
        );
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return this.getHologramEntry(entry, place, this.customLeaderboardType.getHologramEntry());
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place, @Nullable String format) {
        return ColorUtils.toColoredLegacy(
                (format == null ? this.customLeaderboardType.getHologramEntry() : format)
                        .replace("<place>", place + "")
                        .replace("<entry>", this.playerManager.getPlayerNameByIdSafe(entry.getUniqueId()))
                        .replace("<points>", (int) entry.getValue() + "")
        );
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        return ColorUtils.toColoredLegacy(
                this.customLeaderboardType.getHologramNoEntry()
                        .replace("<place>", place + "")
        );
    }
}
