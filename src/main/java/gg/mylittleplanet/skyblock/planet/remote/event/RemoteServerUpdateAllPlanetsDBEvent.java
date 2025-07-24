package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

@Getter
@RequiredArgsConstructor
public class RemoteServerUpdateAllPlanetsDBEvent extends RemoteServerEvent {
    private final @NotNull Set<RemotePlanetData> remotePlanetDataSet;
}
