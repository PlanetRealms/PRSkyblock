package com.planetrealms.skyblock.planet.remote.communication.player;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

/**
 * Requests that the planet's hosting server apply a changed planet setting.
 */
@Getter
@NotNullByDefault
public class PlanetPlayerChangePlanetSettingRequest extends PlanetPlayerRequest<Boolean> {
    private final PlanetSettingImpl setting;
    private final String valueString;

    public PlanetPlayerChangePlanetSettingRequest(UUID planetId,
                                                  UUID playerId,
                                                  PlanetSettingImpl setting,
                                                  String valueString) {
        super(planetId, playerId);
        this.setting = setting;
        this.valueString = valueString;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
