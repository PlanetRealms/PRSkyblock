package gg.mylittleplanet.skyblock.ability;

import lombok.Getter;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public abstract class BaseAbility implements Listener {
    private final float chance;

    public BaseAbility(float chance) {
        this.chance = chance;
        INSTANCE.registerListener(this);
    }

    public boolean shouldActivate() {
        return Math.random() <= chance;
    }

    public boolean isSameAs(@NotNull BaseAbility other) {
        return this.getClass().equals(other.getClass());
    }
}
