package gg.mylittleplanet.skyblock.chat.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a private message is sent from a server.
 * This event is used to notify the remote server that a message was sent.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerPrivateMessageEvent extends RemoteEvent {
    private final @NotNull UUID sourceId;
    private final @NotNull UUID targetId;
    private final @NotNull String targetServer;
    private final @NotNull String message;
}
