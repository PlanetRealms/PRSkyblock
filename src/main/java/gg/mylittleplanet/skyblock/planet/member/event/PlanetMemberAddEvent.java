package gg.mylittleplanet.skyblock.planet.member.event;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is called when a planet adds a member to its list of members.
 */
@Getter
public class PlanetMemberAddEvent extends PlanetMemberEvent {

    public PlanetMemberAddEvent(@NotNull PlanetData data, @NotNull UUID playerId) {
        super(data, playerId);
    }
}
