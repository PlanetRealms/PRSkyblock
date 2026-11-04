package com.planetrealms.skyblock.player.chat.filter.ai.remote.event;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.remote.event.ForwardEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Requests execution of an AI chat-filter offence action on the server currently hosting the player.
 */
@Getter
@RequiredArgsConstructor
public class ForwardAiChatFilterActionEvent extends ForwardEvent<Boolean> {
    private final @NotNull UUID playerId;
    private final int offenceCount;
    private final @Nullable String filter;
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
