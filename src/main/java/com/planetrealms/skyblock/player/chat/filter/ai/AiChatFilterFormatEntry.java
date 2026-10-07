package com.planetrealms.skyblock.player.chat.filter.ai;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * Reusable obfuscation format learned from an AI-classified chat message.
 */
@Entity(value = "chat.ai_filter_formats", useDiscriminator = false)
@AllArgsConstructor
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class AiChatFilterFormatEntry {

    @Id
    private @NotNull String id;

    private @NotNull List<@NotNull String> separators;

    private boolean repeatedCharacters;

    private @NotNull Map<@NotNull String, @NotNull List<@NotNull String>> substitutions = Map.of();
}
