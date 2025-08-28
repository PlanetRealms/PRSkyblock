package gg.mylittleplanet.skyblock.player.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Event called when an MLPPlayer's data is loaded on player join.
 */
@Getter
public class MLPPlayerJoinEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull MLPPlayer mlpPlayer;

    public MLPPlayerJoinEvent(@NotNull MLPPlayer mlpPlayer) {
        super(true);
        this.mlpPlayer = mlpPlayer;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
