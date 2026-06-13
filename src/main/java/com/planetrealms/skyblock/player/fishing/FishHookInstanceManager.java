package com.planetrealms.skyblock.player.fishing;

import com.planetrealms.commons.data.DataMapManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class FishHookInstanceManager extends DataMapManager<UUID, FishHookInstance> {

    @Override
    public boolean remove(@NotNull UUID key) {
        if (this.has(key)) {
            final var hookInstance = this.get(key);
            hookInstance.killHook();
        }
        return super.remove(key);
    }
}
