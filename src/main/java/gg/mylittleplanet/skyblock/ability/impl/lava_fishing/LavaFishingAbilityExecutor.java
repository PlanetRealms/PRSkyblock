package gg.mylittleplanet.skyblock.ability.impl.lava_fishing;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
import org.jetbrains.annotations.NotNull;

public class LavaFishingAbilityExecutor extends AbilityExecutor<LavaFishingAbility, LavaFishingAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull LavaFishingAbility ability, @NotNull LavaFishingAbilityExecutionContext context) {
        final PlayerStartFishingEvent event = context.getFishingEvent();
        final float timeMultiplier = ability.getTimeMultiplier();
        event.setMinWaitTicks((int) (event.getMinWaitTicks() / timeMultiplier));
        event.setMaxWaitTicks((int) (event.getMaxWaitTicks() / timeMultiplier));

        return true;
    }

    @Override
    public boolean isComparable() {
        return true;
    }

    @Override
    public int compare(@NotNull LavaFishingAbilityExecutionContext context, @NotNull LavaFishingAbility ability, @NotNull LavaFishingAbility other) {
        return Float.compare(ability.getTimeMultiplier(), other.getTimeMultiplier());
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }
}
