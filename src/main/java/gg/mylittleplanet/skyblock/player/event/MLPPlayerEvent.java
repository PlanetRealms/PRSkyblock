package gg.mylittleplanet.skyblock.player.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

@Getter
public abstract class MLPPlayerEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull MLPPlayer player;

    public MLPPlayerEvent(@NotNull MLPPlayer player) {
        super(!Bukkit.isPrimaryThread());
        this.player = player;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
