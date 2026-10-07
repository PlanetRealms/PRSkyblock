package com.planetrealms.skyblock.player.chat.filter.ai.remote.event;

import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Broadcast when one backend learns a new canonical AI chat filter or spelling variant.
 */
@Getter
@RequiredArgsConstructor
public class RemoteAiChatFilterLearnedEvent extends RemoteEvent {
    private final @NotNull String filter;
    private final @Nullable String variant;
}
