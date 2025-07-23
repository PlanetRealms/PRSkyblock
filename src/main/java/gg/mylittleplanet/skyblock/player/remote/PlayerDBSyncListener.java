package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStartEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemoteServerStartEvent.class)
public class PlayerDBSyncListener implements EventSubscriber<RemoteServerStartEvent> {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();

    @Override
    public void onEvent(@NotNull RemoteServerStartEvent remoteServerStartEvent) throws Throwable {

    }
}
