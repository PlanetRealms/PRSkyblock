package com.planetrealms.skyblock.server;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.event.server.UpstreamServerStartupEvent;
import com.planetrealms.protocol.server.ProtocolServerData;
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

    public void informServerStartup() {
        final ProtocolServerData remoteServerData = ProtocolServerData.build();
        INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(new UpstreamServerStartupEvent(remoteServerData))
                .thenAccept(data -> {
                    if (data == null || !data.accepted())
                        throw new IllegalStateException("Proxy rejected the server startup snapshot.");
                    INSTANCE.getAuctionHouseManager().replaceSnapshot(data.auctionItems());
                    INSTANCE.getAuctionHistoryManager().replaceSnapshot(data.auctionHistory());
                    INSTANCE.getBoosterManager().replaceSnapshot(data.globalBoosters());
                    DEBUG_LOGGER.info(DebugSourceImpl.SERVER_CONNECTION,
                            "Successfully established communication to upstream and synchronized global caches.");
                })
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.SERVER_CONNECTION, "Unable to inform upstream about server startup. Retrying in 3 seconds.", ex);

                    this.taskScheduler.schedule(Tasks.later(INSTANCE, 60L, ctx -> this.informServerStartup()));

                    return null;
                });
    }
}
