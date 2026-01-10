package gg.mylittleplanet.skyblock.server.proxy;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import org.jetbrains.annotations.NotNull;

public class ProxyEvent extends RemoteEvent {
    private final @NotNull String eventId;

    public ProxyEvent() {
        this.eventId = this.getClass().getAnnotation(MLPProxyEvent.class).value();
    }

    @Override
    public final @NotNull String getEventId() { // not using Lombok here, I want it to be final so no overrides
        return this.eventId;
    }
}
