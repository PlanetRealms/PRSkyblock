package gg.mylittleplanet.skyblock.player.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class RemotePlayerLockReleaseEvent extends RemotePlayerEvent {
    public RemotePlayerLockReleaseEvent(@NotNull UUID playerId) {
        super(playerId);
    }
}
