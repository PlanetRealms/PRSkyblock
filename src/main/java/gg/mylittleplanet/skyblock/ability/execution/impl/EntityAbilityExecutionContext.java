package gg.mylittleplanet.skyblock.ability.execution.impl;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import lombok.Getter;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

@Getter
public class EntityAbilityExecutionContext<T extends Ability> extends AbilityExecutionContext<T> {
    private final @NotNull LivingEntity entity;

    public EntityAbilityExecutionContext(@NotNull Class<T> abilityClass, @NotNull LivingEntity entity) {
        super(abilityClass);
        this.entity = entity;
    }
}
