package com.planetrealms.skyblock.planet.remote.event.player.member;

import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * Event triggered when a {@link PlanetMember}'s {@link AbstractSetting} on a remote planet are changed.
 * This event is used to notify the remote server about changes in a member's settings
 * and should be used to synchronize the member's settings across different servers.
 */
@Getter
public class ForwardPlanetPlayerChangedMemberSettingEvent extends RemotePlanetPlayerEvent {
    private final @NotNull PlanetMemberSettingImpl setting;
    private final @NotNull UUID memberId;
    private final @NotNull Object value;
    private final @NotNull String valueString;
    private final @NotNull Set<@NotNull UUID> members;
    private final @NotNull PRSound sound;

    public ForwardPlanetPlayerChangedMemberSettingEvent(@NotNull UUID planetId,
                                                       @NotNull UUID playerId,
                                                       @NotNull UUID memberId,
                                                       @NotNull PlanetMemberSettingImpl setting,
                                                       @NotNull Object value,
                                                       @NotNull String valueString,
                                                       @NotNull Set<@NotNull UUID> members,
                                                       @NotNull PRSound sound) {
        super(planetId, playerId);
        this.memberId = memberId;
        this.setting = setting;
        this.value = value;
        this.valueString = valueString;
        this.members = members;
        this.sound = sound;
    }
}
