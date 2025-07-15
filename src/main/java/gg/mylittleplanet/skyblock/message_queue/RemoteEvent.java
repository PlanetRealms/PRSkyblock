package gg.mylittleplanet.skyblock.message_queue;

import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

public interface RemoteEvent extends RabbitEvent {

    @Override
    default @NotNull String getInstanceId() {
        return MLPSkyblock.INSTANCE.getServerId();
    }
}
