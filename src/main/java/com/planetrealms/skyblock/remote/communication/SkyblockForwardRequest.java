package com.planetrealms.skyblock.remote.communication;

import com.planetrealms.protocol.communication.ForwardRequest;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

/**
 * A request for another server to perform an action and return an RPC response.
 */
public abstract class SkyblockForwardRequest<T> extends ForwardRequest<T> {

    @Override
    public abstract @NotNull Type getResponseType();
}
