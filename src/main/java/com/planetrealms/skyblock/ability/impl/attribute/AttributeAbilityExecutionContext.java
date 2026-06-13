package com.planetrealms.skyblock.ability.impl.attribute;

import com.planetrealms.skyblock.ability.AbilityValueApplyTracker;
import com.planetrealms.skyblock.ability.execution.impl.EntityAbilityExecutionContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
public class AttributeAbilityExecutionContext extends EntityAbilityExecutionContext<AttributeAbility>
        implements AbilityValueApplyTracker<AttributeAbility, AttributeModifier> {
    private final @NotNull Map<@NotNull AttributeAbility, @NotNull AttributeModifier> appliedValues = new HashMap<>();

    public AttributeAbilityExecutionContext(@NotNull LivingEntity entity) {
        super(AttributeAbility.class, entity);
    }
}
