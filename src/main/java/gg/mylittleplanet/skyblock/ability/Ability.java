package gg.mylittleplanet.skyblock.ability;

import lombok.Getter;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Represents a generic ability with a chance to activate.
 */
@Getter
public abstract class Ability implements Listener {
    private final float chance;

    public Ability(float chance) {
        this.chance = chance;
        INSTANCE.registerListener(this);
    }

    public boolean shouldActivate() {
        return Math.random() <= chance;
    }

    public boolean isSameAs(@NotNull Ability other) {
        return this.getClass().equals(other.getClass());
    }
}
