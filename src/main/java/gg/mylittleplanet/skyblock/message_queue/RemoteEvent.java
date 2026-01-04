package gg.mylittleplanet.skyblock.message_queue;

import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Base class for remote events that are sent over RabbitMQ.
 * Provides the instance ID of the server where the event originated.
 */
@Getter
@RequiredArgsConstructor
public abstract class RemoteEvent implements RabbitEvent {
    private final @NotNull String originServerId;

    public RemoteEvent() {
        this.originServerId = MLPSkyblock.INSTANCE.getServerId();
    }
}
