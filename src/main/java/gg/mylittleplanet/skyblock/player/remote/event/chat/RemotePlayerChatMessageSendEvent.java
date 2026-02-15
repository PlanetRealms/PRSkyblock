package gg.mylittleplanet.skyblock.player.remote.event.chat;

import gg.mylittleplanet.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

/**
 * Event triggered when a chat message is sent from a server.
 * This event is used to notify the remote server that a message was sent.
 *
 * @implNote If allowedViewers is empty, all players can see the message.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerChatMessageSendEvent extends RemoteEvent {
    private final @NotNull UUID sourcePlayerId;
    private final @Nullable String logPrefix;
    private final @NotNull Set<@NotNull UUID> allowedViewers;
    private final @NotNull String message;
}
