package gg.mylittleplanet.skyblock.ability;

import lombok.Getter;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

@Getter
public class EntityAbilityContext<T extends BaseAbility> extends BaseAbilityContext<T> {
    private final @NotNull LivingEntity entity;

    public EntityAbilityContext(@NotNull Class<T> abilityClass, @NotNull LivingEntity entity) {
        super(abilityClass);
        this.entity = entity;
    }
}
