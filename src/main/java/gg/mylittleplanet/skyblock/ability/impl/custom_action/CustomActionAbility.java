package gg.mylittleplanet.skyblock.ability.impl.custom_action;

import gg.mylittleplanet.skyblock.ability.BaseAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class CustomActionAbility extends BaseAbility {
    private final @NotNull List<@NotNull String> actions;

    public CustomActionAbility(float chance, @NotNull List<@NotNull String> actions) {
        super(chance);
        this.actions = actions;
    }

    @Override
    public boolean isSameAs(@NotNull BaseAbility ability) {
        return false;
    }
}
