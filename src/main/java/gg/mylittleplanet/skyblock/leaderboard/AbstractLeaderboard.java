package gg.mylittleplanet.skyblock.leaderboard;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;


public abstract class AbstractLeaderboard {

    public abstract @NotNull List<@NotNull LeaderboardEntry> loadAction();
    public abstract @Nullable LeaderboardEntry getEntry(@NotNull Player player);
    public abstract @NotNull List<@NotNull Component> getHologramHeader();
    public abstract @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place);
    public abstract @NotNull String getNoHologramEntry(int place);
}


