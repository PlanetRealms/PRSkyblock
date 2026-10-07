package com.planetrealms.skyblock.player.chat.filter.ai.remote.event;

import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * Broadcast when one backend learns a reusable AI chat obfuscation format.
 */
@Getter
@RequiredArgsConstructor
public class RemoteAiChatFilterFormatLearnedEvent extends RemoteEvent {
    private final @NotNull List<@NotNull String> separators;
    private final boolean repeatedCharacters;
    private final @NotNull Map<@NotNull String, @NotNull List<@NotNull String>> substitutions;
}
