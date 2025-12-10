package gg.mylittleplanet.skyblock.planet.remote.event.level;

import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class RemotePlanetLevelThresholdReachedEvent extends RemotePlanetEvent {
    private final int requirementIndex;
    private final float requirementThreshold;

    public RemotePlanetLevelThresholdReachedEvent(@NotNull UUID planetId,
                                            int requirementIndex,
                                            float requirementThreshold) {
        super(planetId);
        this.requirementIndex = requirementIndex;
        this.requirementThreshold = requirementThreshold;
    }
}
