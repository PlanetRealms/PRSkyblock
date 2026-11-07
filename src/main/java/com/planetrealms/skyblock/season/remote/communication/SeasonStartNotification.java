package com.planetrealms.skyblock.season.remote.communication;

import com.planetrealms.protocol.communication.RemoteEvent;
import lombok.RequiredArgsConstructor;

/**
 * Event triggered when a remote server starts a new season.
 * This event is used to notify the remote servers that a new season can start.
 */
@RequiredArgsConstructor
public class SeasonStartNotification extends RemoteEvent {

}
