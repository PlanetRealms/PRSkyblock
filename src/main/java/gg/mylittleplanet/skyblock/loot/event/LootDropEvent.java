package gg.mylittleplanet.skyblock.loot.event;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

@Getter
public abstract class LootDropEvent extends MLPPlayerEvent {
    private final @NotNull DropCause cause;
    private final @NotNull List<@NotNull ItemStack> drops;

    public LootDropEvent(@NotNull MLPPlayer player,
                         @NotNull DropCause cause,
                         @NotNull List<@NotNull ItemStack> drops) {
        super(player);
        this.cause = cause;
        this.drops = drops;
    }

    @Override
    public boolean callEvent() {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.LOOT_EVENT,
                String.format(
                        "Calling LootDropEvent for player %s with cause %s and %s drops",
                        this.getPlayer().getPlayerName(),
                        this.getCause().name(),
                        this.getDrops().stream()
                                .map(ItemStack::toString)
                                .toList()
                )
        );
        return super.callEvent();
    }

    public enum DropCause {
        MINING,
        FARMING,
        SLAYING,
        FISHING,
    }
}
