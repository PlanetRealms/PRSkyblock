package gg.mylittleplanet.skyblock.planet.upgrade;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@Getter
@RequiredArgsConstructor
public abstract class PlanetUpgradeConfig<T> extends HashMap<@NotNull Integer, @NotNull T> {

    public int getMaxUpgrade() {
        return this.size();
    }
}
