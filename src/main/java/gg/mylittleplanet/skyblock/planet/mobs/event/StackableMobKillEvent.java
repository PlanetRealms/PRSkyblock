package gg.mylittleplanet.skyblock.planet.mobs.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called when a stacked mob is killed.
 */
@Getter
@Setter
public class StackableMobKillEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final @Nullable MLPPlayer killer;
    private final @NotNull LivingEntity entity;
    private final int previousStack;
    // can be 0 if the mob was fully killed
    private int newStack;
    private boolean cancelled = false;

    public StackableMobKillEvent(@Nullable MLPPlayer killer,
                                 @NotNull LivingEntity entity,
                                 int previousStack,
                                 int newStack) {
        this.killer = killer;
        this.entity = entity;
        this.previousStack = previousStack;
        this.newStack = newStack;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
