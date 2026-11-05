package com.planetrealms.skyblock.planet.remote.communication.player.member;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

/**
 * Requests that the planet's hosting server apply a changed member setting.
 */
@Getter
@NotNullByDefault
public class PlanetPlayerChangeMemberSettingRequest extends PlanetPlayerRequest<Boolean> {
    private final UUID memberId;
    private final PlanetMemberSettingImpl setting;
    private final Object value;

    public PlanetPlayerChangeMemberSettingRequest(UUID planetId,
                                                  UUID playerId,
                                                  UUID memberId,
                                                  PlanetMemberSettingImpl setting,
                                                  Object value) {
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
