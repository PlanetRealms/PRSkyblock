package com.planetrealms.skyblock.planet.remote.event;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.toolkit.message_queue.RemoteRPCEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class RemotePlanetLoadRequestEvent extends RemoteRPCEvent<RemotePlanetData> {
    private final @NotNull UUID planetId;

    @Override
    public @NotNull Type getResponseType() {
        return RemotePlanetData.class;
    }
}