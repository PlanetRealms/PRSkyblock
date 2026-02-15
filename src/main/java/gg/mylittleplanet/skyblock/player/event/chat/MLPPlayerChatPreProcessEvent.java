package gg.mylittleplanet.skyblock.player.event.chat;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class MLPPlayerChatPreProcessEvent extends MLPPlayerEvent {
    private final @NotNull String message;
    private final @NotNull Set<@NotNull UUID> allowedViewers;
    private @Nullable String logPrefix;
    private @NotNull String format;

    public MLPPlayerChatPreProcessEvent(@NotNull MLPPlayer player,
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