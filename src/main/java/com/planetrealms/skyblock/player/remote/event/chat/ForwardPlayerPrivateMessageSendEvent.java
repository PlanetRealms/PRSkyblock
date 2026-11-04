package com.planetrealms.skyblock.player.remote.event.chat;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.remote.event.ForwardEvent;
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
public class ForwardPlayerPrivateMessageSendEvent extends ForwardEvent<Boolean> {
    private final @NotNull UUID sourceId;
    private final @NotNull UUID targetId;
    private final @NotNull String targetServer;
    private final @NotNull String formattedMessage;
    private final @NotNull String rawMessage;
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
