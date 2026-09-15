package com.planetrealms.skyblock.ability.impl.drop_to_inv;

import com.planetrealms.skyblock.ability.execution.AbilityExecutor;
import com.planetrealms.skyblock.player.PRPlayer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class DropToInvAbilityExecutor extends AbilityExecutor<DropToInvAbility, DropToInvAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull DropToInvAbility ability, @NotNull DropToInvAbilityExecutionContext context) {
        final PRPlayer prPlayer = context.getPlayer();
        final Player player = prPlayer.getOnlinePlayer();
        final Location location = context.getDropLocation();

        final var itemsToDrop = context.getItemsToDrop();

        itemsToDrop.forEach(drop ->
                player.getInventory().addItem(drop).values().forEach(itemStack ->
                        context.getDroppedItems().add(
                                location.getWorld().dropItemNaturally(location, itemStack)
                        )
                )
        );
        return true;
    }

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }

    @Override
    public boolean isCorrectType(@NotNull DropToInvAbilityExecutionContext context, @NotNull DropToInvAbility ability) {
        return ability.getType() == context.getType();
    }
}