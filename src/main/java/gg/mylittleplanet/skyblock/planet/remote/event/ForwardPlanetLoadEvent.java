package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.toolkit.message_queue.RemoteRPCEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class ForwardPlanetLoadEvent extends RemoteRPCEvent<RemotePlanetLoadEvent> {
    private final @NotNull UUID planetId;

    @Override
    public @NotNull Class<RemotePlanetLoadEvent> getResponseType() {
        return RemotePlanetLoadEvent.class;
    }
}