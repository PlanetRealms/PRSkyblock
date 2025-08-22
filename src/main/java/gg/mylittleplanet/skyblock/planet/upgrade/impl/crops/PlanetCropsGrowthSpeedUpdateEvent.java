package gg.mylittleplanet.skyblock.planet.upgrade.impl.crops;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public class PlanetCropsGrowthSpeedUpdateEvent extends Event {
    private final @NotNull PlanetData planetData;

    private static final HandlerList HANDLERS = new HandlerList();

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
