package gg.mylittleplanet.skyblock.server.remote;

import gg.mylittleplanet.commons.logger.DebugLogger;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

public interface SkyblockRemoteEventSubscriber<E> extends RemoteEventSubscriber<E, Void> {

    @Override
    default @NotNull DebugLogger getDebugLogger() {
        return DEBUG_LOGGER;
    }
}
