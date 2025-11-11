package gg.mylittleplanet.skyblock.loot.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class StackableMobLootDropEvent extends LootDropEvent {
    private final @NotNull LivingEntity entity;

    public StackableMobLootDropEvent(@NotNull MLPPlayer player,
                                     @NotNull List<@NotNull ItemStack> drops,
                                     @NotNull LivingEntity entity
    ) {
        super(player, DropCause.SLAYING, drops);
        this.entity = entity;
    }
}
