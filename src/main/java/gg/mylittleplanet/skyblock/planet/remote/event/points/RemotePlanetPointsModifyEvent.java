package gg.mylittleplanet.skyblock.planet.remote.event.points;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is called when planet points need to be modified
 * on a remote server.
 */
@Getter
public class RemotePlanetPointsModifyEvent extends RemotePlanetEvent {
    private final @NotNull PlanetPointsSourceType sourceType;
    private final @NotNull PlanetPointsContext context;

    public RemotePlanetPointsModifyEvent(@NotNull UUID planetId,
                                         @NotNull PlanetPointsSourceType sourceType,
                                         @NotNull PlanetPointsContext context) {
        super(planetId);
        this.sourceType = sourceType;
        this.context = context;
    }
}
