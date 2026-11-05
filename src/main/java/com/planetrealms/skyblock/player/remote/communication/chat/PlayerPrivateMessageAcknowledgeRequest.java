package com.planetrealms.skyblock.player.remote.communication.chat;

import com.planetrealms.protocol.communication.RemoteEvent;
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
public class PlayerPrivateMessageAcknowledgeRequest extends RemoteEvent {
    private final @NotNull UUID targetId;
    private final @NotNull String message;
}
