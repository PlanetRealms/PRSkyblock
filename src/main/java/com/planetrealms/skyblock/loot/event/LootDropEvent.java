package com.planetrealms.skyblock.loot.event;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerEvent;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@Getter
public abstract class LootDropEvent extends PRPlayerEvent {
    private final @NotNull DropCause cause;
    private final @NotNull List<@NotNull ItemStack> drops;

    public LootDropEvent(@NotNull PRPlayer player,
                         @NotNull DropCause cause,
                         @NotNull List<@NotNull ItemStack> drops) {
        super(player);
        this.cause = cause;
        this.drops = drops;
        DEBUG_LOGGER.debug(
                DebugSourceImpl.LOOT_DROP_EVENT,
                String.format("LootDropEvent created for player %s with cause %s and drops %s", player.getPlayerNameSafe(), cause, drops)
        );
    }

    public enum DropCause {
        MINING,
        FARMING,
        SLAYING,
        FISHING,
    }
}
