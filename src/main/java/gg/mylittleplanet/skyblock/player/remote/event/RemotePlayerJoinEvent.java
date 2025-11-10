package gg.mylittleplanet.skyblock.player.remote.event;

import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.URL;

/**
 * Represents an event that is triggered when a remote player joins the server and their data is loaded.
 * The old player name will be null if the player is joining for the first time.
 * It might also be same as the new player name if the player has not changed their name.
 */
@Getter
public class RemotePlayerJoinEvent extends RemotePlayerEvent {
    private final @NotNull RemotePlayerData remotePlayerData;
    private final @NotNull String playerName;
    private final @Nullable URL skinTexture;
    private final @Nullable String oldPlayerName;
    private final boolean initialJoin;

    public RemotePlayerJoinEvent(@NotNull RemotePlayerData remotePlayerData,
                                 @NotNull String playerName,
                                 @Nullable URL skinTexture,
                                 @Nullable String oldPlayerName,
                                 boolean initialJoin) {
        super(remotePlayerData.getPlayerId());
        this.remotePlayerData = remotePlayerData;
        this.playerName = playerName;
        this.skinTexture = skinTexture;
        this.oldPlayerName = oldPlayerName;
        this.initialJoin = initialJoin;
    }
}
