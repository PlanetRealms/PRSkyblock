package gg.mylittleplanet.skyblock.planet.remote.event.player.member;

import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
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
public class RemotePlanetPlayerChangedMemberSettingEvent extends RemotePlanetPlayerEvent {
    private final @NotNull PlanetMemberSettingImpl setting;
    private final @NotNull UUID memberId;
    private final @NotNull Object value;
    private final @NotNull String valueString;
    private final @NotNull Set<@NotNull UUID> members;
    private final @NotNull ConfigSound sound;

    public RemotePlanetPlayerChangedMemberSettingEvent(@NotNull UUID planetId,
                                                       @NotNull UUID playerId,
                                                       @NotNull UUID memberId,
                                                       @NotNull PlanetMemberSettingImpl setting,
                                                       @NotNull Object value,
                                                       @NotNull String valueString,
                                                       @NotNull Set<@NotNull UUID> members,
                                                       @NotNull ConfigSound sound) {
        super(planetId, playerId);
        this.memberId = memberId;
        this.setting = setting;
        this.value = value;
        this.valueString = valueString;
        this.members = members;
        this.sound = sound;
    }
}
