package gg.mylittleplanet.skyblock.server.remote;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCEvent;
import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCEventSubscriber;
import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

// FIXME attempt to merge into protocol? (Wega)
public interface SkyblockRPCRequestSubscriber<E extends RPCEvent<?>> extends RPCEventSubscriber<E> {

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
