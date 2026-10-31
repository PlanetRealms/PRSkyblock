package com.planetrealms.skyblock.player.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class RemotePlayerPlaytimeUpdateEvent extends RemotePlayerEvent {
    private final long playtimeMillis;

    public RemotePlayerPlaytimeUpdateEvent(@NotNull UUID playerId, long playtimeMillis) {
        super(playerId);
        this.playtimeMillis = playtimeMillis;
    }
}
