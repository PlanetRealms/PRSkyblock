package gg.mylittleplanet.skyblock.planet.member.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.event.PlanetEvent;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This is the base class for all planet member-related events.
 */
@Getter
public abstract class PlanetMemberEvent extends PlanetEvent {
    private final @NotNull UUID playerId;

    public PlanetMemberEvent(@NotNull PlanetInstance instance, @NotNull UUID playerId) {
        super(instance);
        this.playerId = playerId;
    }
}
