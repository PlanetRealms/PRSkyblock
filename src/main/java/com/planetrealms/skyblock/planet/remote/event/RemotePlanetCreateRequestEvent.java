package com.planetrealms.skyblock.planet.remote.event;

import com.planetrealms.skyblock.player.remote.event.RemotePlayerRPCEvent;
import com.planetrealms.toolkit.message_queue.RemoteRPCEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * This forwards a planet creation with the RPC feature.
 * Expects a {@link RemotePlanetLoadEvent} as a response.
 */
@Getter
public class RemotePlanetCreateRequestEvent extends RemotePlayerRPCEvent<RemotePlanetLoadEvent> {
    private final @NotNull String template;

    public RemotePlanetCreateRequestEvent(@NotNull UUID playerId, @NotNull String template) {
        super(playerId);
        this.template = template;
    }

    @Override
    public @NotNull Type getResponseType() {
        return RemotePlanetLoadEvent.class;
    }
}