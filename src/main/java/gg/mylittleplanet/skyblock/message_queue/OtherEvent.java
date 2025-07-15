package gg.mylittleplanet.skyblock.message_queue;

import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class OtherEvent implements RabbitEvent {
    private final @NotNull String message;
}
