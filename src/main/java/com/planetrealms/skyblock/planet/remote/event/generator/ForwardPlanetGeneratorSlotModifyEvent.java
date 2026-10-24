package com.planetrealms.skyblock.planet.remote.event.generator;

import com.planetrealms.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class ForwardPlanetGeneratorSlotModifyEvent extends RemotePlanetEvent {
    private final @NotNull ModifyOperation operation;
    private final int slots;

    public ForwardPlanetGeneratorSlotModifyEvent(@NotNull UUID planetId, @NotNull ModifyOperation operation, int slots) {
        super(planetId);
        this.operation = operation;
        this.slots = slots;
    }

    public enum ModifyOperation {
        ADD, SET, REMOVE
    }
}
