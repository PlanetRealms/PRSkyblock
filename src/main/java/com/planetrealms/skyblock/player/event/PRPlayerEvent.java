package com.planetrealms.skyblock.player.event;

import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

@Getter
public abstract class PRPlayerEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull PRPlayer player;

    public PRPlayerEvent(@NotNull PRPlayer player) {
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
