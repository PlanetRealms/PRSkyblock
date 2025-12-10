package gg.mylittleplanet.skyblock.planet.settings.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.event.PlanetEvent;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a planet setting is changed. Local event.
 */
@Getter
public class PlanetSettingChangeEvent extends PlanetEvent {
    private final @NotNull PlanetSettingImpl settingImpl;

    public PlanetSettingChangeEvent(@NotNull PlanetInstance planetInstance, @NotNull PlanetSettingImpl settingImpl) {
        super(planetInstance);
        this.settingImpl = settingImpl;
    }
}
