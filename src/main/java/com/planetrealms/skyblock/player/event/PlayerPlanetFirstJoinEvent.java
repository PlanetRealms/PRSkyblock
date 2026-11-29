package com.planetrealms.skyblock.player.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Event called when a planet's owner joins their newly created planet for the first time.
 */
@Getter
public class PlayerPlanetFirstJoinEvent extends PRPlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull PlanetInstance planetInstance;

    public PlayerPlanetFirstJoinEvent(@NotNull PRPlayer player, @NotNull PlanetInstance planetInstance) {
        super(player);
        this.planetInstance = planetInstance;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
