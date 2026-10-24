package com.planetrealms.skyblock.planet.remote.event.player.upgrade;

import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerRPCEvent;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
public class ForwardPlanetPlayerUpgradeEvent extends ForwardPlanetPlayerRPCEvent<Boolean> {
    private final @NotNull PlanetUpgrade planetUpgrade;

    public ForwardPlanetPlayerUpgradeEvent(@NotNull UUID planetId,
                                          @NotNull UUID playerId,
                                          @NotNull PlanetUpgrade planetUpgrade) {
        super(planetId, playerId);
        this.planetUpgrade = planetUpgrade;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
