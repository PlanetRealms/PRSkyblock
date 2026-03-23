package gg.mylittleplanet.skyblock.booster.item;

import gg.mylittleplanet.skyblock.booster.BoosterType;
import gg.mylittleplanet.skyblock.booster.remote.RemoteBoosterTarget;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

@AllArgsConstructor
@Data
public class BoosterItem {
    private @NotNull BoosterType type;
    private @NotNull RemoteBoosterTarget target;
    private float multiplier;
    private long duration;

    public boolean isPermanent() {
        return this.duration == -1;
    }
}
