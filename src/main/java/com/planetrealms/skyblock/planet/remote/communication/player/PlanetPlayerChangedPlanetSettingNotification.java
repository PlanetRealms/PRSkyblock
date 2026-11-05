package com.planetrealms.skyblock.planet.remote.communication.player;

import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Set;
import java.util.UUID;

/**
 * This event is fired when a player changes a setting on a planet.
 * It announces the setting change for cross-server notifications and GUI refreshes.
 * The authoritative update uses a separate Forward event.
 */
@Getter
@NotNullByDefault
public class PlanetPlayerChangedPlanetSettingNotification extends PlanetPlayerNotification {
    private final PlanetSettingImpl setting;
    private final String valueString;
    private final Set<UUID> members;
    private final PRSound sound;

    public PlanetPlayerChangedPlanetSettingNotification(UUID planetId,
                                                        UUID playerId,
                                                        PlanetSettingImpl setting,
                                                        String valueString,
                                                        Set<UUID> members,
                                                        PRSound sound) {
        super(planetId, playerId);
        this.setting = setting;
        this.valueString = valueString;
        this.members = members;
        this.sound = sound;
    }
}
