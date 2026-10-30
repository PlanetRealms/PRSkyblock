package com.planetrealms.skyblock.server.remote;

import com.planetrealms.skyblock.remote.event.ForwardRPCEvent;

/**
 * Restricts Skyblock-to-Skyblock RPC request subscribers to forwarded operations.
 * Protocol downstream requests continue using SkyblockRPCRequestSubscriber.
 */
public interface ForwardRPCRequestSubscriber<E extends ForwardRPCEvent<?>>
        extends SkyblockRPCRequestSubscriber<E> {
}
