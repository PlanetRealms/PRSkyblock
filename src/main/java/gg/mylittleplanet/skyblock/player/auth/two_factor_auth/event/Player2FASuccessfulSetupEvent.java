package gg.mylittleplanet.skyblock.player.auth.two_factor_auth.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@RequiredArgsConstructor
@Getter
public class Player2FASuccessfulSetupEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final @NotNull UUID playerId;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
