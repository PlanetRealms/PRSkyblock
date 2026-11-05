package com.planetrealms.skyblock.planet.remote.communication.player;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Requests that the planet's hosting server apply a changed planet setting.
 */
@Getter
public class PlanetPlayerChangePlanetSettingRequest extends PlanetPlayerRequest<Boolean> {
    private final @NotNull PlanetSettingImpl setting;
    private final @NotNull String valueString;

    public PlanetPlayerChangePlanetSettingRequest(@NotNull UUID planetId,
                                                      @NotNull UUID playerId,
                                                      @NotNull PlanetSettingImpl setting,
                                                      @NotNull String valueString) {
        super(planetId, playerId);
        this.setting = setting;
        this.valueString = valueString;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
