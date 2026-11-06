package com.planetrealms.skyblock.player.event.chat;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class PRPlayerChatMessageSendEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final @NotNull UUID sender;
    private final @NotNull Component message;
    private final @NotNull Set<@NotNull UUID> allowedViewers;

    public PRPlayerChatMessageSendEvent(@NotNull UUID sender,
                                         @NotNull Component message,
                                         @NotNull Set<@NotNull UUID> allowedViewers) {
        super(!Bukkit.isPrimaryThread());
        this.sender = sender;
        this.message = message;
        this.allowedViewers = allowedViewers;
    }

    @UnmodifiableView
    public @NotNull Set<@NotNull UUID> getAllowedViewers() {
        return Collections.unmodifiableSet(this.allowedViewers);
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
