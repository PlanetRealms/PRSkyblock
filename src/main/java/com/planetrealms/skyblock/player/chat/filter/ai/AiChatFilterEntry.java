package com.planetrealms.skyblock.player.chat.filter.ai;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Entity(value = "chat.ai_filters", useDiscriminator = false)
@AllArgsConstructor
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class AiChatFilterEntry {

    @Id
    private @NotNull String filter;

    private @NotNull List<@NotNull String> variants = List.of();
}
