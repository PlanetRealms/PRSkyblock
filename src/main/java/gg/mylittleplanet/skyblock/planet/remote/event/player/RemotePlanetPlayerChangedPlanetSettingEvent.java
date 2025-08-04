package gg.mylittleplanet.skyblock.planet.remote.event.player;

import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * This event is fired when a player changes a setting on a planet.
 * It is used to notify the server about the change so that it can update the planet's data accordingly.
 */
@Getter
public class RemotePlanetPlayerChangedPlanetSettingEvent extends RemotePlanetPlayerEvent {
    private final @NotNull PlanetSettingImpl setting;
    private final @NotNull Object value;
    private final @NotNull String valueString;
    private final @NotNull Set<@NotNull UUID> members;
    private final @NotNull ConfigSound sound;

    public RemotePlanetPlayerChangedPlanetSettingEvent(@NotNull UUID planetId,
                                                       @NotNull UUID playerId,
                                                       @NotNull PlanetSettingImpl setting,
                                                       @NotNull Object value,
                                                       @NotNull String valueString,
                                                       @NotNull Set<@NotNull UUID> members,
                                                       @NotNull ConfigSound sound) {
        super(planetId, playerId);
        this.setting = setting;
        this.value = value;
        this.valueString = valueString;
        this.members = members;
        this.sound = sound;
    }
}
