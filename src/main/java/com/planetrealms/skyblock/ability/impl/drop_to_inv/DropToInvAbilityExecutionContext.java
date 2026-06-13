package com.planetrealms.skyblock.ability.impl.drop_to_inv;

import com.planetrealms.skyblock.ability.execution.impl.PlayerAbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Setter
@Getter
public class DropToInvAbilityExecutionContext extends PlayerAbilityExecutionContext<DropToInvAbility> {
    private final @NotNull DropToInvAbility.Type type;
    private final @NotNull Location dropLocation;
    private final @NotNull Collection<@NotNull ItemStack> itemsToDrop;
    private final @NotNull List<@NotNull Item> droppedItems = new ArrayList<>();

    public DropToInvAbilityExecutionContext(@NotNull PRPlayer player,
                                            @NotNull DropToInvAbility.Type type,
                                            @NotNull Location dropLocation,
                                            @NotNull Collection<@NotNull ItemStack> itemsToDrop) {
        super(DropToInvAbility.class, player);
        this.type = type;
        this.dropLocation = dropLocation;
        this.itemsToDrop = itemsToDrop;
    }
}
