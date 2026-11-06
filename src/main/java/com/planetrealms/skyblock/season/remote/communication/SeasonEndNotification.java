package com.planetrealms.skyblock.season.remote.communication;

import com.planetrealms.skyblock.season.GlobalSeasonData;
import com.planetrealms.protocol.communication.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote server ends the current season.
 * This event is used to notify the remote servers that the season is ending.
 */
@RequiredArgsConstructor
@Getter
public class SeasonEndNotification extends RemoteEvent {
    private final @NotNull GlobalSeasonData data;
}
