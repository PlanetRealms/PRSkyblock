package com.planetrealms.skyblock.server;

import com.planetrealms.protocol.DebugSourceImpl;
import com.planetrealms.protocol.event.server.UpstreamServerStartupEvent;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.skyblock.utils.ErrorLog;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Used to inform upstream about this server starting.
 * If it fails 5 times, it'll give up.
 */
public class ServerStartupManager {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public void informServerStartup(final int tries) {
        final ProtocolServerData remoteServerData = ProtocolServerData.build();
        INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(new UpstreamServerStartupEvent(remoteServerData))
                .thenAccept(result -> DEBUG_LOGGER.info(DebugSourceImpl.PROTOCOL_COMMUNICATION, "Successfully established communication to upstream."))
                .exceptionally(ex -> {
                    if (tries >= 5) {
                        ErrorLog.unexpectedError(DebugSourceImpl.PROTOCOL_COMMUNICATION, "Giving up after 5 tries to connect to upstream.", ex);
                        return null;
                    }

                    ErrorLog.unexpectedError(DebugSourceImpl.PROTOCOL_COMMUNICATION, "Unable to inform upstream about server startup. Retrying in 3 seconds.", ex);

                    final int nextTry = tries + 1;
                    this.taskScheduler.schedule(Tasks.later(INSTANCE, 60L, ctx -> this.informServerStartup(nextTry)));

                    return null;
                });
    }
}
