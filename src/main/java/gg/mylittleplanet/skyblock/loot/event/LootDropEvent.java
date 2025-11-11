package gg.mylittleplanet.skyblock.loot.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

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

    public enum DropCause {
        MINING,
        FARMING,
        SLAYING,
        FISHING,
    }
}
