package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.protocol.booster.ProtocolBooster;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/** Immutable scalar copy of mutable ProtocolBooster. */
public record RemoteBooster(UUID uuid, BoosterType type, float multiplier, long startTime, long expireTime) {
    public static @NotNull RemoteBooster of(@NotNull ProtocolBooster booster) {
        return new RemoteBooster(
                booster.getUuid(),
                booster.getType(),
                booster.getMultiplier(),
                booster.getStartTime(),
                booster.getExpireTime()
        );
    }

    public boolean isPermanent() {
        return expireTime == -1L;
    }
}
