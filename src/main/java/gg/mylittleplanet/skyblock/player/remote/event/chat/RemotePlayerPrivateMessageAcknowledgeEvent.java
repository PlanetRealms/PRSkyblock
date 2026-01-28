package gg.mylittleplanet.skyblock.player.remote.event.chat;

import gg.mylittleplanet.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a private message was received by a server, and
 * the server sends an acknowledgement back with the message formatted on their side.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerPrivateMessageAcknowledgeEvent extends RemoteEvent {
    private final @NotNull UUID targetId;
    private final @NotNull String message;
}
