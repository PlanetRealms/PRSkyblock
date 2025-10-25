package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class DropToInvAbilityHandler extends PetSkinAbilityHandler<DropToInvAbility, DropToInvAbilityContext> {

    @Override
    public void apply(@NotNull DropToInvAbility ability, @NotNull DropToInvAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final Location location = context.getDropLocation();

        final var itemsToDrop = context.getItemsToDrop();

        itemsToDrop.forEach(drop ->
                player.getInventory().addItem(drop).values().forEach(itemStack ->
                        location.getWorld().dropItemNaturally(location, itemStack)
                )
        );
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
    public boolean isCorrectType(@NotNull DropToInvAbilityContext context, @NotNull DropToInvAbility ability) {
        return ArrayUtils.contains(ability.getTypes(), context.getType());
    }
}