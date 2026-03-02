package gg.mylittleplanet.skyblock.server;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.event.server.UpstreamServerStartupEvent;
import gg.mylittleplanet.protocol.server.ProtocolServerData;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
                        ErrorLog.unexpectedError(DebugSourceImpl.PROTOCOL_COMMUNICATION, "Giving up after 5 tries to connect to upstream.");
                        return null;
                    }

                    ErrorLog.unexpectedError(DebugSourceImpl.PROTOCOL_COMMUNICATION, "Unable to inform upstream about server startup. Retrying in 3 seconds.");

                    final int nextTry = tries + 1;
                    this.taskScheduler.schedule(Tasks.later(INSTANCE, 60L, ctx -> this.informServerStartup(nextTry)));

                    return null;
                });
    }
}
