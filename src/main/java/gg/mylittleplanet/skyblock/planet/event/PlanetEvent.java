package gg.mylittleplanet.skyblock.planet.event;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

/**
 * This is the base class for all planet-related events.
 * It provides access to the {@link PlanetInstance} associated with the event.
 */
@Getter
public abstract class PlanetEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull PlanetInstance planetInstance;

    public PlanetEvent(@NotNull PlanetInstance planetInstance) {
        super(!Bukkit.isPrimaryThread());
        this.planetInstance = planetInstance;
    }

    @Override
    public boolean callEvent() {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_EVENTS,
                String.format(
                        "Calling planet event %s for planet %s",
                        this.getClass().getSimpleName(),
                        this.planetInstance.getPlanetData().getPlanetId()
                )
        );
        return super.callEvent();
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
