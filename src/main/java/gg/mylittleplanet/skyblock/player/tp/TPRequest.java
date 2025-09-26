package gg.mylittleplanet.skyblock.player.tp;

import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record TPRequest(@NotNull UUID senderId, @NotNull UUID targetId, @NotNull Type type, long expirationTime) {

    /**
     * Enum representing the type of teleportation.
     * Either teleporting a player away to another location or bringing the other player here.
     */
    @RequiredArgsConstructor
    @Getter
    public enum Type {
        TP_AWAY(MLPMessages.PLAYER_TPA_SENT,
                MLPMessages.PLAYER_TPA_RECEIVED,
                MLPMessages.PLAYER_TPA_ACCEPTED_SENDER,
                MLPMessages.PLAYER_TPA_ACCEPTED
        ),
        TP_HERE(
                MLPMessages.PLAYER_TPAHERE_SENT,
                MLPMessages.PLAYER_TPAHERE_RECEIVED,
                MLPMessages.PLAYER_TPAHERE_ACCEPTED_SENDER,
                MLPMessages.PLAYER_TPAHERE_ACCEPTED
        );

        private final @NotNull ConfigProperty<String> requestMessageSender;
        private final @NotNull ConfigProperty<String> requestMessageTarget;
        private final @NotNull ConfigProperty<String> acceptedMessageSender;
        private final @NotNull ConfigProperty<String> acceptedMessageTarget;
    }
}
