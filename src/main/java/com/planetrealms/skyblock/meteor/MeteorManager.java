package com.planetrealms.skyblock.meteor;

import com.planetrealms.commons.data.DataMapManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class MeteorManager extends DataMapManager<UUID, Meteor> {

    public @NotNull UUID getUnusedRandomId() {
        UUID random = UUID.randomUUID();
        while (this.has(random))
            random = UUID.randomUUID();

        return random;
    }
}
