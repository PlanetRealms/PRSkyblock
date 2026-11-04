package com.planetrealms.skyblock.loot.event;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerEvent;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@Getter
@NotNullByDefault
public abstract class LootDropEvent extends PRPlayerEvent {
    private final DropCause cause;
    private final List<ItemStack> drops;

    public LootDropEvent(PRPlayer player,
                         DropCause cause,
                         List<ItemStack> drops) {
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
