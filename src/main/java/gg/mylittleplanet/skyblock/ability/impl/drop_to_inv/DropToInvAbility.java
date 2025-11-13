
package gg.mylittleplanet.skyblock.ability.impl.drop_to_inv;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class DropToInvAbility extends Ability {
    private final @NotNull Type type;

    public DropToInvAbility(float chance, @NotNull Type type) {
        super(chance);
        this.type = type;
    }

    @Override
    public boolean isSameAs(@NotNull Ability other) {
        if (!(other instanceof DropToInvAbility otherDrop)) return false;
        return this.type == otherDrop.type;
    }

    public enum Type {
        BLOCK,
        ENTITY,
        FISHING
    }
}
