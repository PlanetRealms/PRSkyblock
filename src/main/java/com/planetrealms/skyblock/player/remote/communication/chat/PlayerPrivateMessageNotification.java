package com.planetrealms.skyblock.player.remote.communication.chat;

import com.planetrealms.protocol.communication.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Announces a private message for cross-server logging and spy visibility.
 * This event does not deliver the message to its recipient.
 */
@Getter
@RequiredArgsConstructor
public class PlayerPrivateMessageNotification extends RemoteEvent {
    private final @NotNull UUID sourceId;
    private final @NotNull UUID targetId;
    private final @NotNull String targetServer;
    private final @NotNull String rawMessage;
}
