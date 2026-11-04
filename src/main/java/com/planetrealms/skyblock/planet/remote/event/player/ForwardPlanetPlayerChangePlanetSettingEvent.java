package com.planetrealms.skyblock.planet.remote.event.player;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Requests that the planet's hosting server apply a changed planet setting.
 */
@Getter
public class ForwardPlanetPlayerChangePlanetSettingEvent extends ForwardPlanetPlayerEvent<Boolean> {
    private final @NotNull PlanetSettingImpl setting;
    private final @NotNull String valueString;

    public ForwardPlanetPlayerChangePlanetSettingEvent(@NotNull UUID planetId,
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
