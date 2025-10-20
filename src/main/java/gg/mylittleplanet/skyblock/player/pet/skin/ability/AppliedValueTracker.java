package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

// FIXME name better
public interface AppliedValueTracker<T extends PetSkinAbility, V> {
    @NotNull Map<@NotNull T, @NotNull List<V>> getAppliedValues();
}
