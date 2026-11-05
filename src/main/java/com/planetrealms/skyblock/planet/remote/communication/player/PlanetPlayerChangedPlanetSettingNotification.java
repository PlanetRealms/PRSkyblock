package com.planetrealms.skyblock.planet.remote.communication.player;

import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * This event is fired when a player changes a setting on a planet.
 * It announces the setting change for cross-server notifications and GUI refreshes.
 * The authoritative update uses a separate Forward event.
 */
@Getter
public class PlanetPlayerChangedPlanetSettingNotification extends PlanetPlayerNotification {
    private final @NotNull PlanetSettingImpl setting;
    private final @NotNull String valueString;
    private final @NotNull Set<@NotNull UUID> members;
    private final @NotNull PRSound sound;

    public PlanetPlayerChangedPlanetSettingNotification(@NotNull UUID planetId,
                                                       @NotNull UUID playerId,
                                                       @NotNull PlanetSettingImpl setting,
                                                       @NotNull String valueString,
                                                       @NotNull Set<@NotNull UUID> members,
                                                       @NotNull PRSound sound) {
        super(planetId, playerId);
        this.setting = setting;
        this.valueString = valueString;
        this.members = members;
        this.sound = sound;
    }
}
