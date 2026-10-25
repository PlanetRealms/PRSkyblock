package com.planetrealms.skyblock.leaderboard.custom;

import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.CustomLeaderboard;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;


@RequiredArgsConstructor
@Getter
public class CustomLeaderboardType {
    private final @NotNull String leaderboardType;
    private transient final @NotNull AbstractLeaderboard leaderboard = new CustomLeaderboard(this);
}
