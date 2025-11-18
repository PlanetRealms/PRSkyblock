package gg.mylittleplanet.skyblock.leaderboard.custom;

import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.impl.CustomLeaderboard;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@RequiredArgsConstructor
@Getter
public class CustomLeaderboardType {
    private final @NotNull String leaderboardType;
    private final @NotNull List<@NotNull String> hologramHeader;
    private final @NotNull String hologramEntry;
    private final @NotNull String hologramNoEntry;
    private transient final @NotNull AbstractLeaderboard leaderboard = new CustomLeaderboard(this);
}
