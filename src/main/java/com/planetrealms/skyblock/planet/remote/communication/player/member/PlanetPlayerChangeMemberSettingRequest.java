package com.planetrealms.skyblock.planet.remote.communication.player.member;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Requests that the planet's hosting server apply a changed member setting.
 */
@Getter
public class PlanetPlayerChangeMemberSettingRequest extends PlanetPlayerRequest<Boolean> {
    private final @NotNull UUID memberId;
    private final @NotNull PlanetMemberSettingImpl setting;
    private final @NotNull Object value;

    public PlanetPlayerChangeMemberSettingRequest(@NotNull UUID planetId,
                                                       @NotNull UUID playerId,
                                                       @NotNull UUID memberId,
                                                       @NotNull PlanetMemberSettingImpl setting,
                                                       @NotNull Object value) {
        super(planetId, playerId);
        this.memberId = memberId;
        this.setting = setting;
        this.value = value;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
