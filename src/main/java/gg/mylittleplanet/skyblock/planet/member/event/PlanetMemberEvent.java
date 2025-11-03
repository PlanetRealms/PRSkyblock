package gg.mylittleplanet.skyblock.planet.member.event;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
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
public abstract class PlanetMemberEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull PlanetData planetData;
    private final @NotNull UUID playerId;

    public PlanetMemberEvent(@NotNull PlanetData planetData, @NotNull UUID playerId) {
        super(!Bukkit.isPrimaryThread());
        this.planetData = planetData;
        this.playerId = playerId;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
