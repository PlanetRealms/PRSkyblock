package com.planetrealms.skyblock.loot.event;

import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;

@Getter
@NotNullByDefault
public class StackableMobLootDropEvent extends LootDropEvent {
    private final LivingEntity entity;

    public StackableMobLootDropEvent(PRPlayer player,
                                     List<ItemStack> drops,
                                     LivingEntity entity
    ) {
        super(player, DropCause.SLAYING, drops);
        this.entity = entity;
    }
}
