package gg.mylittleplanet.skyblock.leaderboard.impl;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.custom.CustomLeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.entry.LeaderboardEntry;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@RequiredArgsConstructor
public class CustomLeaderboard extends AbstractLeaderboard {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final @NotNull CustomLeaderboardType customLeaderboardType;

    @Override
    public @NotNull String getLeaderboardName() {
        return this.customLeaderboardType.getLeaderboardType();
    }

    @Override
    public void loadAction() {
        for (MLPPlayer player : this.playerManager.getPlayerLeaderboard()) {
            final LeaderboardEntry entry = LeaderboardEntry.forCustomLeaderboard(player, this.customLeaderboardType.getLeaderboardType());
            this.addEntry(entry);
        }
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return null;

        return LeaderboardEntry.forCustomLeaderboard(mlpPlayer, this.customLeaderboardType.getLeaderboardType());
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        return ColorUtils.color(
                this.customLeaderboardType.getHologramHeader()
        );
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return ColorUtils.toColoredLegacy(
                this.customLeaderboardType.getHologramEntry()
                        .replace("<place>", place + "")
                        .replace("<entry>", this.playerManager.getPlayerNameByIdSafe(entry.getUniqueId()))
                        .replace("<points>", (int)entry.getValue() + "")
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
