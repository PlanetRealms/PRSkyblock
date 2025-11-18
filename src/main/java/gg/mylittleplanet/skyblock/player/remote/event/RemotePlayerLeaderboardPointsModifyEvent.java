package gg.mylittleplanet.skyblock.player.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents an event that is triggered when leaderboard points are updated on a remote server.
 */
@Getter
public class RemotePlayerLeaderboardPointsModifyEvent extends RemotePlayerEvent {
    private final @NotNull String leaderboardName;
    private final double previousValue;
    private final double newValue;

    public RemotePlayerLeaderboardPointsModifyEvent(@NotNull UUID playerId,
                                                    @NotNull String leaderboardName,
                                                    double previousValue,
                                                    double newValue) {
        super(playerId);
        this.leaderboardName = leaderboardName;
        this.previousValue = previousValue;
        this.newValue = newValue;
    }
}
