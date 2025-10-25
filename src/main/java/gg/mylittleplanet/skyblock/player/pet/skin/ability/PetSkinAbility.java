package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import lombok.Getter;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public abstract class PetSkinAbility implements Listener {
    private final float chance;

    public PetSkinAbility(float chance) {
        this.chance = chance;
        INSTANCE.registerListener(this);
    }

    public boolean shouldActivate() {
        return Math.random() <= chance;
    }

    public boolean isSimilar(@NotNull PetSkinAbility other) {
        return this.getClass().equals(other.getClass());
    }
}
