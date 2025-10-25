package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.block_drop_to_inv;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class BlockDropToInvAbilityHandler extends PetSkinAbilityHandler<BlockDropToInvAbility, BlockDropToInvAbilityContext> {

    @Override
    public void apply(@NotNull BlockDropToInvAbility ability, @NotNull BlockDropToInvAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final ItemStack tool = player.getInventory().getItemInMainHand();
        final Block block = context.getBukkitEvent().getBlock();

        final var itemsToDrop = context.getItemsToDrop();

        if (itemsToDrop.isEmpty())
            itemsToDrop.addAll(block.getDrops(tool, player));

        context.getBukkitEvent().setDropItems(false);
        itemsToDrop.forEach(drop -> {
            player.getInventory().addItem(drop).values().forEach(itemStack ->
                    block.getWorld().dropItemNaturally(block.getLocation(), itemStack)
            );
        });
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