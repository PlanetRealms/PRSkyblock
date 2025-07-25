package gg.mylittleplanet.skyblock.message_queue;

import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Base class for remote events that are sent over RabbitMQ.
 * Provides the instance ID of the server where the event originated.
 */
@Getter
public abstract class RemoteEvent implements RabbitEvent {
    private final @NotNull String instanceId = MLPSkyblock.INSTANCE.getServerId();
}
