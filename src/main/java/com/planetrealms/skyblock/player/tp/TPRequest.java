package com.planetrealms.skyblock.player.tp;

import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.toolkit.config.property.ConfigProperty;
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
        TP_AWAY(PRMessages.PLAYER_TPA_SENT,
                PRMessages.PLAYER_TPA_RECEIVED,
                PRMessages.PLAYER_TPA_ACCEPTED_SENDER,
                PRMessages.PLAYER_TPA_ACCEPTED
        ),
        TP_HERE(
                PRMessages.PLAYER_TPAHERE_SENT,
                PRMessages.PLAYER_TPAHERE_RECEIVED,
                PRMessages.PLAYER_TPAHERE_ACCEPTED_SENDER,
                PRMessages.PLAYER_TPAHERE_ACCEPTED
        );

        private final @NotNull ConfigProperty<String> requestMessageSender;
        private final @NotNull ConfigProperty<String> requestMessageTarget;
        private final @NotNull ConfigProperty<String> acceptedMessageSender;
        private final @NotNull ConfigProperty<String> acceptedMessageTarget;
    }
}
