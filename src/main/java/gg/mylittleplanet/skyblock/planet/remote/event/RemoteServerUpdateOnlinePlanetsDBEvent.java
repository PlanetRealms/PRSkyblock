package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * Event triggered to synchronize all online planets' data from one server to another.
 * This is done because the remote server might've loaded later when some servers were already running
 * with their own planets and the remote server needs to know about them.
 * So this event basically sends that data over to the remote server.
 */
@Getter
@RequiredArgsConstructor
public class RemoteServerUpdateOnlinePlanetsDBEvent extends RemoteServerEvent {
    private final @NotNull Set<RemotePlanetData> remotePlanetDataSet;
}
