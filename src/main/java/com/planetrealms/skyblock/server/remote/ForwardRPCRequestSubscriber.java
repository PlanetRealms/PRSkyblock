package com.planetrealms.skyblock.server.remote;

import com.planetrealms.skyblock.remote.event.ForwardEvent;

/**
 * Restricts Skyblock-to-Skyblock RPC request subscribers to forwarded operations.
 * Protocol downstream requests continue using SkyblockRPCRequestSubscriber.
 */
public interface ForwardRPCRequestSubscriber<E extends ForwardEvent<?>>
        extends SkyblockRPCRequestSubscriber<E> {
}
