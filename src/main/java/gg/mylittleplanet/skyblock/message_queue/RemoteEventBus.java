package gg.mylittleplanet.skyblock.message_queue;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEventBus;
import org.jetbrains.annotations.NotNull;

/**
 * A specialized event bus for handling remote events in a distributed system using RabbitMQ.
 * This class extends the RabbitEventBus to provide functionality specific to remote events.
 */
public class RemoteEventBus extends RabbitEventBus<RemoteEvent> {

    public RemoteEventBus(@NotNull String exchangeName, @NotNull Gson gson, @NotNull Channel channel, @NotNull String instanceId) {
        super(exchangeName, gson, channel, instanceId, RemoteEvent.class);
    }
}
