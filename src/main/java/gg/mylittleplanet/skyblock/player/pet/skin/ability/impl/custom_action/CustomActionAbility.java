package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class CustomActionAbility extends PetSkinAbility {
    private final @NotNull List<@NotNull String> actions;

    public CustomActionAbility(float chance, @NotNull List<@NotNull String> actions) {
        super(chance);
        this.actions = actions;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        // FIXME are we sure??
        return ability instanceof CustomActionAbility;
    }
}
