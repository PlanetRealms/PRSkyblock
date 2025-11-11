package gg.mylittleplanet.skyblock.ability.impl.attribute;

import gg.mylittleplanet.skyblock.ability.AbilityValueApplyTracker;
import gg.mylittleplanet.skyblock.ability.EntityAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
public class AttributeAbilityContext extends EntityAbilityContext<AttributeAbility>
        implements AbilityValueApplyTracker<AttributeAbility, AttributeModifier> {
    private final @NotNull Map<@NotNull AttributeAbility, @NotNull AttributeModifier> appliedValues = new HashMap<>();

    public AttributeAbilityContext(@NotNull LivingEntity entity) {
        super(AttributeAbility.class, entity);
    }
}
