package gg.mylittleplanet.skyblock.ability.impl.potion;

import gg.mylittleplanet.skyblock.ability.EntityAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class PotionAbilityContext extends EntityAbilityContext<PotionAbility> {

    public PotionAbilityContext(@NotNull LivingEntity entity) {
        super(PotionAbility.class, entity);
    }
}
