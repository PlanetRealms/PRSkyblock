package gg.mylittleplanet.skyblock.player.remote.event;

import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an event that is triggered when MLPPlayer is updated on a remote server.
 */
@Getter
public class RemotePlayerDataModifyEvent extends RemotePlayerEvent {
    private final @NotNull RemotePlayerData data;
    public RemotePlayerDataModifyEvent(@NotNull RemotePlayerData data) {
        super(data.getPlayerId());
        this.data = data;
    }
}
