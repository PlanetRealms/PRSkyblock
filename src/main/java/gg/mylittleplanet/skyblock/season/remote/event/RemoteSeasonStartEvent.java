package gg.mylittleplanet.skyblock.season.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.RequiredArgsConstructor;

/**
 * Event triggered when a remote server starts a new season.
 * This event is used to notify the remote servers that a new season can start.
 */
@RequiredArgsConstructor
public class RemoteSeasonStartEvent extends RemoteEvent {

}
