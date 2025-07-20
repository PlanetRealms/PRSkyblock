package gg.mylittleplanet.skyblock.planet.remote.planet.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public class RemotePlanetEvent extends RemoteEvent {
    private final @NotNull RemotePlanetData planetData;
}
