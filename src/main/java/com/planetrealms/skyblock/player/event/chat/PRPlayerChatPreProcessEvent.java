package com.planetrealms.skyblock.player.event.chat;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerEvent;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class PRPlayerChatPreProcessEvent extends PRPlayerEvent {
    private final @NotNull String message;
    private final @NotNull Set<@NotNull UUID> allowedViewers;
    private @Nullable String logPrefix;
    private @NotNull String format;

    public PRPlayerChatPreProcessEvent(@NotNull PRPlayer player,
                                        @NotNull String message,
                                        @NotNull Set<@NotNull UUID> allowedViewers,
                                        @Nullable String logPrefix,
                                        @NotNull String format) {
        super(player);
        this.message = message;
        this.allowedViewers = allowedViewers;
        this.logPrefix = logPrefix;
        this.format = format;
    }
}