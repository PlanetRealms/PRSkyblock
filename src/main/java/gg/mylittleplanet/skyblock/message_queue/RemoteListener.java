package gg.mylittleplanet.skyblock.message_queue;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitListener;
import org.jetbrains.annotations.NotNull;

/**
 * A listener for remote events that extends the RabbitListener class.
 * This class is responsible for handling remote events received from RabbitMQ.
 */
public class RemoteListener extends RabbitListener<RemoteEvent> {

    public RemoteListener(@NotNull Channel channel, @NotNull Gson gson, @NotNull EventBus<RemoteEvent> localEventBus, @NotNull String instanceId) {
        super(channel, gson, localEventBus, instanceId);
    }
}
