package gg.mylittleplanet.skyblock.planet.remote.event.level;

    import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is called when the threshold (eg, 25%) for a level requirement
 * is reached, and members need to be notified.
 */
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
