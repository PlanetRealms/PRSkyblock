package com.planetrealms.skyblock.player.remote.communication.chat;

import com.planetrealms.protocol.communication.RemoteEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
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
@AllArgsConstructor
public class PlayerChatMessageSendNotification extends RemoteEvent {
    private final @NotNull UUID sourcePlayerId;
    private final @Nullable String logPrefix;
    private final @NotNull Set<@NotNull UUID> allowedViewers;
    private final @NotNull String message;
    private final @NotNull Set<String> mentionedPlayerNames;

    public PlayerChatMessageSendNotification(@NotNull UUID sourcePlayerId,
                                           @Nullable String logPrefix,
                                           @NotNull Set<UUID> allowedViewers,
                                           @NotNull String message) {
        this(sourcePlayerId, logPrefix, allowedViewers, message, Set.of());
    }
}
