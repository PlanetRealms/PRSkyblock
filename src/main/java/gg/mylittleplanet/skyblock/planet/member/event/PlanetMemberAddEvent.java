package gg.mylittleplanet.skyblock.planet.member.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is called when a planet adds a member to its list of members.
 */
@Getter
public class PlanetMemberAddEvent extends PlanetMemberEvent {

    public PlanetMemberAddEvent(@NotNull PlanetInstance instance, @NotNull UUID playerId) {
        super(instance, playerId);
    }
}
