package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

@Getter
public class PotionAbility extends PetSkinAbility {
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
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        if (!(ability instanceof PotionAbility other)) return false;

        return this.effectType.equals(other.effectType);
    }
}
