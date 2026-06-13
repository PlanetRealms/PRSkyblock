package com.planetrealms.skyblock.player.remote.event.tp;

import com.planetrealms.skyblock.player.tp.TPRequest;
import com.planetrealms.skyblock.server.remote.event.RemoteServerEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Event triggered to synchronize all tp requests data from one server to another.
 * This is done because the remote server might've loaded later when some servers were already running
 * with their own players and the remote server needs to know about them.
 * So this event basically sends that data over to the remote server.
 */
@Getter
@RequiredArgsConstructor
public class RemoteServerUpdateTPRequestsEvent extends RemoteServerEvent {
    private final @NotNull List<@NotNull TPRequest> pendingRequests;
}
