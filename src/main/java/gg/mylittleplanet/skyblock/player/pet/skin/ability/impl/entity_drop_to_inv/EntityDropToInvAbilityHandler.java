package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.entity_drop_to_inv;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class EntityDropToInvAbilityHandler extends PetSkinAbilityHandler<EntityDropToInvAbility, EntityDropToInvAbilityContext> {

    @Override
    public void apply(@NotNull EntityDropToInvAbility ability, @NotNull EntityDropToInvAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final Entity killedEntity = context.getKilledEntity();
        final var itemsToDrop = context.getItemsToDrop();

        itemsToDrop.forEach(drop ->
                player.getInventory().addItem(drop).values().forEach(itemStack ->
                        killedEntity.getWorld().dropItemNaturally(killedEntity.getLocation(), itemStack)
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
}