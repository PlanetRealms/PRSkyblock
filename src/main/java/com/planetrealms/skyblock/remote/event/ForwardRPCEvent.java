package com.planetrealms.skyblock.remote.event;

import com.planetrealms.toolkit.message_queue.RemoteRPCEvent;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

/**
 * A request for another server to perform an action and return an RPC response.
 */
public abstract class ForwardRPCEvent<T> extends RemoteRPCEvent<T> {

    @Override
    public abstract @NotNull Type getResponseType();
}
