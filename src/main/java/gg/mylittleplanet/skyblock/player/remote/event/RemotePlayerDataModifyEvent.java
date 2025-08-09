package gg.mylittleplanet.skyblock.player.remote.event;

import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an event that is triggered when a remote player joins the server.
 * The old player name will be null if the player is joining for the first time.
 * It might also be same as the new player name if the player has not changed their name.
 */
@Getter
public class RemotePlayerDataModifyEvent extends RemotePlayerEvent {
    private final @NotNull RemotePlayerData data;
    public RemotePlayerDataModifyEvent(@NotNull RemotePlayerData data) {
        super(data.getPlayerId());
        this.data = data;
    }
}
