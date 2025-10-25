package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class DoubleOreAbilityHandler extends PetSkinAbilityHandler<DoubleOreAbility, DoubleOreAbilityContext> {

    @Override
    public void apply(@NotNull DoubleOreAbility ability, @NotNull DoubleOreAbilityContext context) {
        final BlockBreakEvent event = context.getEvent();
        final Block block = event.getBlock();
        block.setMetadata("blockbreakevent-ignore", new FixedMetadataValue(INSTANCE, true));

        final Player player = event.getPlayer();

        final BlockBreakEvent newEvent = new BlockBreakEvent(block, player);
        if (!newEvent.callEvent()) return; // call it again to get double break events

        block.removeMetadata("blockbreakevent-ignore", INSTANCE);
        block.getDrops(player.getInventory().getItemInMainHand(), player).forEach(itemStack ->
                block.getWorld().dropItemNaturally(block.getLocation(), itemStack)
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
