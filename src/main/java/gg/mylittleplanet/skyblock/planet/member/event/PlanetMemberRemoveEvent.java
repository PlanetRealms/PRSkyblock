package gg.mylittleplanet.skyblock.planet.member.event;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is called when a planet removes a member from its list of members.
 */
@Getter
public class PlanetMemberRemoveEvent extends PlanetMemberEvent {

    public PlanetMemberRemoveEvent(@NotNull PlanetData data, @NotNull UUID playerId) {
        super(data, playerId);
    }
}
