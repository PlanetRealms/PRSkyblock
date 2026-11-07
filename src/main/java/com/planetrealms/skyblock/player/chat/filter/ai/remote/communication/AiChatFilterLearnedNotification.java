package com.planetrealms.skyblock.player.chat.filter.ai.remote.communication;

import com.planetrealms.protocol.communication.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Broadcast when one backend learns a canonical AI chat filter or a scoped alias for it.
 */
@Getter
@RequiredArgsConstructor
public class AiChatFilterLearnedNotification extends RemoteEvent {
    private final @NotNull String filter;
    private final @Nullable String alias;
}
