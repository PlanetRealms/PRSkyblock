package gg.mylittleplanet.skyblock.ability.impl.crop_trampling;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.bukkit.event.player.PlayerInteractEvent;
import org.jetbrains.annotations.NotNull;

public class CropTramplingAbilityExecutor extends AbilityExecutor<CropTramplingAbility, CropTramplingAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull CropTramplingAbility ability, @NotNull CropTramplingAbilityExecutionContext context) {
        final @NotNull PlayerInteractEvent event = context.getEvent();
        event.setCancelled(true);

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
}
