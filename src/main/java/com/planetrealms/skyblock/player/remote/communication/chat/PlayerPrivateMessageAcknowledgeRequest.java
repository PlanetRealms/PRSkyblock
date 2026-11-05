package com.planetrealms.skyblock.player.remote.communication.chat;

import com.planetrealms.protocol.communication.ForwardRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/** Directed acknowledgement of a successfully delivered private message. */
@Getter
@RequiredArgsConstructor
public final class PlayerPrivateMessageAcknowledgeRequest extends ForwardRequest<Boolean> {
    private final @NotNull UUID targetId;
    private final @NotNull String message;

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
