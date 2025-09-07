package gg.mylittleplanet.skyblock.player.pet.config;

import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record PetImplConfig(
        @NotNull String id,
        float chance,
        @NotNull Map<@NotNull String, @NotNull PetImplTypeConfig> types
) {

    // prevent stackoverflow from toString in PetImplTypeConfig
    @Override
    public String toString() {
        return "PetImplConfig{id='" + id + "', chance=" + chance + ", types=" + types.keySet() + "}";
    }

}
