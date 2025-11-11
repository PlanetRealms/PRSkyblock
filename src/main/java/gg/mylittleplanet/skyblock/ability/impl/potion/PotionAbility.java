package gg.mylittleplanet.skyblock.ability.impl.potion;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

@Getter
public class PotionAbility extends Ability {
    private final @NotNull PotionEffectType effectType;
    private final int amplifier;

    public PotionAbility(float chance,
                         @NotNull PotionEffectType effectType,
                         int amplifier) {
        super(chance);
        this.effectType = effectType;
        this.amplifier = amplifier;
    }

    @Override
    public boolean isSameAs(@NotNull Ability ability) {
        if (!(ability instanceof PotionAbility other)) return false;

        return this.effectType.equals(other.effectType);
    }
}
