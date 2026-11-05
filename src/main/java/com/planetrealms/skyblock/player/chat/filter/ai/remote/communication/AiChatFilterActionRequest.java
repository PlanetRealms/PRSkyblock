package com.planetrealms.skyblock.player.chat.filter.ai.remote.communication;

import java.lang.reflect.Type;

import com.planetrealms.protocol.communication.ForwardRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

/**
 * Requests execution of an AI chat-filter offence action on the server currently hosting the player.
 */
@Getter
@RequiredArgsConstructor
public class AiChatFilterActionRequest extends ForwardRequest<Boolean> {
    private final @NotNull UUID playerId;
    private final int offenceCount;
    private final @Nullable String filter;
    @Override
    public @NonNull Type getResponseType() {
        return Boolean.class;
    }
}
