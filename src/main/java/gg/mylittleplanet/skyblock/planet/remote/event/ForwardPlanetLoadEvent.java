package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.toolkit.message_queue.RemoteRPCEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class ForwardPlanetLoadEvent extends RemoteRPCEvent<RemotePlanetData> {
    private final @NotNull UUID planetId;

    @Override
    public @NotNull Type getResponseType() {
        return RemotePlanetData.class;
    }
}