package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a {@link PlanetMember}'s {@link AbstractSetting} on a remote planet are changed.
 * This event is used to notify the remote server about changes in a member's settings
 * and should be used to synchronize the member's settings across different servers.
 */
@Getter
public class RemotePlanetMemberSettingChangeEvent extends RemotePlanetEvent {
    private final @NotNull UUID memberId;
    private final @NotNull PlanetMemberSettingImpl setting;
    private final @NotNull Object value;

    public RemotePlanetMemberSettingChangeEvent(@NotNull UUID planetId,
                                                @NotNull UUID memberId,
                                                @NotNull PlanetMemberSettingImpl setting,
                                                @NotNull Object value) {
        super(planetId);
        this.memberId = memberId;
        this.setting = setting;
        this.value = value;
    }
}
