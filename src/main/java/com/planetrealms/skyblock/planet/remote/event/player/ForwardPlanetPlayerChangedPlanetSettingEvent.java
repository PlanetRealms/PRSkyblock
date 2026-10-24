package com.planetrealms.skyblock.planet.remote.event.player;

import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * This event is fired when a player changes a setting on a planet.
 * It is used to notify the server about the change so that it can update the planet's data accordingly.
 */
@Getter
public class ForwardPlanetPlayerChangedPlanetSettingEvent extends RemotePlanetPlayerEvent {
    private final @NotNull PlanetSettingImpl setting;
    private final @NotNull Object value;
    private final @NotNull String valueString;
    private final @NotNull Set<@NotNull UUID> members;
    private final @NotNull PRSound sound;

    public ForwardPlanetPlayerChangedPlanetSettingEvent(@NotNull UUID planetId,
                                                       @NotNull UUID playerId,
                                                       @NotNull PlanetSettingImpl setting,
                                                       @NotNull Object value,
                                                       @NotNull String valueString,
                                                       @NotNull Set<@NotNull UUID> members,
                                                       @NotNull PRSound sound) {
        super(planetId, playerId);
        this.setting = setting;
        this.value = value;
        this.valueString = valueString;
        this.members = members;
        this.sound = sound;
    }
}
