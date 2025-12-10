package gg.mylittleplanet.skyblock.meteor;

import gg.mylittleplanet.commons.data.DataMapManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class MeteorManager extends DataMapManager<UUID, Meteor> {

    /**
     * This method is used so the UUIDs don't duplicate.
     * Highly unlikely, but still.
     * @return Unused UUID
     */
    public @NotNull UUID getUnusedRandomId() {
        UUID random = UUID.randomUUID();
        while (this.has(random))
            random = UUID.randomUUID();

        return random;
    }
}
