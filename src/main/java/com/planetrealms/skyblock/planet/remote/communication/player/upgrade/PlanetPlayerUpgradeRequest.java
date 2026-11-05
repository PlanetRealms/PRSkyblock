package com.planetrealms.skyblock.planet.remote.communication.player.upgrade;

import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
@NotNullByDefault
public class PlanetPlayerUpgradeRequest extends PlanetPlayerRequest<Boolean> {
    private final PlanetUpgrade planetUpgrade;

    public PlanetPlayerUpgradeRequest(UUID planetId,
                                      UUID playerId,
                                      PlanetUpgrade planetUpgrade) {
        super(planetId, playerId);
        this.planetUpgrade = planetUpgrade;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
