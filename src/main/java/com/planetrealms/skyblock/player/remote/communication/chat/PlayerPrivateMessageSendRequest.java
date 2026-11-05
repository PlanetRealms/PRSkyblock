package com.planetrealms.skyblock.player.remote.communication.chat;

import java.lang.reflect.Type;

import com.planetrealms.protocol.communication.ForwardRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

/**
 * Event triggered when a private message is sent from a server.
 * This event is used to notify the remote server that a message was sent.
 */
@Getter
@RequiredArgsConstructor
@NotNullByDefault
public class PlayerPrivateMessageSendRequest extends ForwardRequest<Boolean> {
    private final UUID sourceId;
    private final UUID targetId;
    private final String targetServer;
    private final String formattedMessage;
    private final String rawMessage;

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
