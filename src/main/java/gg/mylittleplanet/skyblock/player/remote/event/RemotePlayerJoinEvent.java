package gg.mylittleplanet.skyblock.player.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
public class RemotePlayerJoinEvent extends RemotePlayerEvent {
    private final @NotNull String playerName;
    private final @Nullable String oldPlayerName;

    public RemotePlayerJoinEvent(@NotNull UUID playerId, @NotNull String playerName, @Nullable String oldPlayerName) {
        super(playerId);
        this.playerName = playerName;
        this.oldPlayerName = oldPlayerName;
    }
}
