package gg.mylittleplanet.skyblock.proxy;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import org.jetbrains.annotations.NotNull;

public class ProxyEvent extends RemoteEvent {

    @Override
    public final @NotNull String getEventId() {
        return this.getClass().getAnnotation(MLPProxyEvent.class).value();
    }
}
