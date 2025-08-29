package gg.mylittleplanet.skyblock.season.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.season.GlobalSeasonData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote server ends the current season.
 * This event is used to notify the remote servers that the season is ending.
 */
@RequiredArgsConstructor
@Getter
public class RemoteSeasonEndEvent extends RemoteEvent {
    private final @NotNull GlobalSeasonData data;
}
