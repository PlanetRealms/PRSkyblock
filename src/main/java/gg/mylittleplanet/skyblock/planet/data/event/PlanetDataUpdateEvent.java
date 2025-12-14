package gg.mylittleplanet.skyblock.planet.data.event;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlanetDataUpdateEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull PlanetData planetData;

    public PlanetDataUpdateEvent(@NotNull PlanetData planetData) {
        super(!Bukkit.isPrimaryThread());
        this.planetData = planetData;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
