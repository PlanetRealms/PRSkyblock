package com.planetrealms.skyblock.server.remote;

import com.planetrealms.commons.logger.DebugLogger;
import com.planetrealms.toolkit.message_queue.RemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

public interface SkyblockRemoteEventSubscriber<E> extends RemoteEventSubscriber<E> {

    @Override
    default @NotNull DebugLogger getDebugLogger() {
        return DEBUG_LOGGER;
    }
}
