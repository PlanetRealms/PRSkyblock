package gg.mylittleplanet.skyblock.chat.remote.events;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a chat message is sent from a server.
 * This event is used to notify the remote server that a message was sent.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerChatMessageSendEvent extends RemoteEvent {
    private final @NotNull UUID sourcePlayerId;
    private final @NotNull String message;
}
