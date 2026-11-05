package com.planetrealms.skyblock.planet.remote.communication.player.member;

import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerNotification;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Set;
import java.util.UUID;

/**
 * Event triggered when a {@link PlanetMember}'s {@link AbstractSetting} on a remote planet are changed.
 * It announces a changed member setting for cross-server notifications and GUI refreshes.
 * The authoritative update uses a separate Forward event.
 */
@Getter
@NotNullByDefault
public class PlanetPlayerChangedMemberSettingNotification extends PlanetPlayerNotification {
    private final PlanetMemberSettingImpl setting;
    private final UUID memberId;
    private final String valueString;
    private final Set<UUID> members;
    private final PRSound sound;

    public PlanetPlayerChangedMemberSettingNotification(UUID planetId,
                                                        UUID playerId,
                                                        UUID memberId,
                                                        PlanetMemberSettingImpl setting,
                                                        String valueString,
                                                        Set<UUID> members,
                                                        PRSound sound) {
        super(planetId, playerId);
        this.memberId = memberId;
        this.setting = setting;
        this.valueString = valueString;
        this.members = members;
        this.sound = sound;
    }
}
