package com.planetrealms.skyblock.ability.impl.potion;

import com.planetrealms.skyblock.ability.execution.impl.EntityAbilityExecutionContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class PotionAbilityExecutionContext extends EntityAbilityExecutionContext<PotionAbility> {

    public PotionAbilityExecutionContext(@NotNull LivingEntity entity) {
        super(PotionAbility.class, entity);
    }
}
