package gg.mylittleplanet.skyblock.ability.impl.custom_action;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class CustomActionAbility extends Ability {
    private final @NotNull List<@NotNull String> actions;

    public CustomActionAbility(float chance, @NotNull List<@NotNull String> actions) {
        super(chance);
        this.actions = actions;
    }

    @Override
    public boolean isSameAs(@NotNull Ability ability) {
        return false;
    }
}
