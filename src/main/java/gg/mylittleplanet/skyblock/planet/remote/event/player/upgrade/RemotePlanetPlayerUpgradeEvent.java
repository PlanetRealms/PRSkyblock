package gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerRPCEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
public class RemotePlanetPlayerUpgradeEvent extends RemotePlanetPlayerRPCEvent<Boolean> {
    private final @NotNull PlanetUpgrade planetUpgrade;

    public RemotePlanetPlayerUpgradeEvent(@NotNull UUID planetId,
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
