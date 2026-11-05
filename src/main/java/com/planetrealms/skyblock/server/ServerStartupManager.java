package com.planetrealms.skyblock.server;

import com.planetrealms.protocol.communication.server.ServerStartupRequest;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Registers this backend with the proxy and synchronizes proxy-owned data.
 * Retrying is deliberate: the proxy can restart independently of the backend.
 */
public class ServerStartupManager {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public void informServerStartup() {
        this.requestExecutor
                .requestProxy(new ServerStartupRequest(ProtocolServerData.build()))
                .thenAccept(data -> {
                    if (data == null || !data.accepted()) {
                        throw new IllegalStateException("Proxy rejected the server startup snapshot");
                    }

                    INSTANCE.getAuctionHouseManager().replaceSnapshot(data.auctionItems());
                    INSTANCE.getAuctionHistoryManager().replaceSnapshot(data.auctionHistory());
                    INSTANCE.getBoosterManager().replaceSnapshot(data.globalBoosters());

                    DEBUG_LOGGER.info(
                        DebugSourceImpl.SERVER_CONNECTION,
                        "Successfully established communication with proxy and synchronized global caches"
                    );
                })
                .exceptionally(error -> {
                    DEBUG_LOGGER.error(
                        DebugSourceImpl.SERVER_CONNECTION,
                        "Unable to inform proxy about server startup. Retrying in 3 seconds.",
                        error
                    );
                    this.taskScheduler.schedule(
                            Tasks.later(INSTANCE, 60L, ctx -> this.informServerStartup())
                    );
                    return null;
                });
    }
}
