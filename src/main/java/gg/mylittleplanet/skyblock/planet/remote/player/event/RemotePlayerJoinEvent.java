package gg.mylittleplanet.skyblock.planet.remote.player.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class RemotePlayerJoinEvent extends RemotePlayerEvent {
    private final @NotNull String playerName;

    public RemotePlayerJoinEvent(@NotNull UUID playerId, @NotNull String playerName) {
        super(playerId);
        this.playerName = playerName;
    }
}
