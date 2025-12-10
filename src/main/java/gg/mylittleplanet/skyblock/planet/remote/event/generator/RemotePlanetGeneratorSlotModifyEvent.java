package gg.mylittleplanet.skyblock.planet.remote.event.generator;

import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is called when the generator slots for a planet are
 * modified remotely, and servers need to be updated.
 */
@Getter
public class RemotePlanetGeneratorSlotModifyEvent extends RemotePlanetEvent {
    private final @NotNull ModifyOperation operation;
    private final int slots;

    public RemotePlanetGeneratorSlotModifyEvent(@NotNull UUID planetId, @NotNull ModifyOperation operation, int slots) {
        super(planetId);
        this.operation = operation;
        this.slots = slots;
    }

    public enum ModifyOperation {
        ADD, SET, REMOVE
    }
}
