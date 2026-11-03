package com.planetrealms.skyblock.booster.item;

import com.planetrealms.skyblock.booster.BoosterType;
import com.planetrealms.skyblock.booster.remote.RemoteBoosterTarget;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.jetbrains.annotations.NotNullByDefault;

@AllArgsConstructor
@Data
@NotNullByDefault
public class BoosterItem {
    private BoosterType type;
    private RemoteBoosterTarget target;
    private float multiplier;
    private long duration;

    public boolean isPermanent() {
        return this.duration == -1;
    }
}
