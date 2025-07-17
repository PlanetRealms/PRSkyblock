package gg.mylittleplanet.skyblock.message_queue;

import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public abstract class RemoteEvent implements RabbitEvent {
    private final @NotNull String instanceId = MLPSkyblock.INSTANCE.getServerId();
}
