package com.planetrealms.skyblock.player.chat.filter.ai.remote.event;

import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Broadcast when one backend learns a new canonical AI chat filter.
 */
@Getter
@RequiredArgsConstructor
public class RemoteAiChatFilterLearnedEvent extends RemoteEvent {
    private final @NotNull String filter;
}
