package com.planetrealms.skyblock.planet.remote.communication.player.member;

import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerNotification;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * Event triggered when a {@link PlanetMember}'s {@link AbstractSetting} on a remote planet are changed.
 * It announces a changed member setting for cross-server notifications and GUI refreshes.
 * The authoritative update uses a separate Forward event.
 */
@Getter
public class PlanetPlayerChangedMemberSettingNotification extends PlanetPlayerNotification {
    private final @NotNull PlanetMemberSettingImpl setting;
    private final @NotNull UUID memberId;
    private final @NotNull String valueString;
    private final @NotNull Set<@NotNull UUID> members;
    private final @NotNull PRSound sound;

    public PlanetPlayerChangedMemberSettingNotification(@NotNull UUID planetId,
                                                       @NotNull UUID playerId,
                                                       @NotNull UUID memberId,
                                                       @NotNull PlanetMemberSettingImpl setting,
                                                       @NotNull String valueString,
                                                       @NotNull Set<@NotNull UUID> members,
                                                       @NotNull PRSound sound) {
        super(planetId, playerId);
        this.memberId = memberId;
        this.setting = setting;
        this.valueString = valueString;
        this.members = members;
        this.sound = sound;
    }
}
