package com.planetrealms.skyblock.server.remote;

import com.planetrealms.skyblock.remote.event.ForwardRPCEvent;
import com.planetrealms.event.impl.rabbitmq.rpc.RPCEventSubscriber;
import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

public interface SkyblockRPCRequestSubscriber<E extends ForwardRPCEvent<?>> extends RPCEventSubscriber<E> {

    @Override
    default @NotNull CompletableFuture<RPCResponse<?>> onEvent(@NotNull E e) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_EVENTS,
                String.format("Received remote request event: %s", e)
        );
        return this.onEventInternal(e);
    }

    @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull E event);
}
