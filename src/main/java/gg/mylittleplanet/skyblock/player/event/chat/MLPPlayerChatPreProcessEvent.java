package gg.mylittleplanet.skyblock.player.event.chat;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class MLPPlayerChatPreProcessEvent extends MLPPlayerEvent {
    private final @NotNull String message;
    private final @NotNull Set<@NotNull UUID> allowedViewers;
    private @NotNull String format;

    public MLPPlayerChatPreProcessEvent(@NotNull MLPPlayer player,
                                        @NotNull String message,
                                        @NotNull Set<@NotNull UUID> allowedViewers,
                                        @NotNull String format) {
        super(player);
        this.message = message;
        this.allowedViewers = allowedViewers;
        this.format = format;
    }
}
