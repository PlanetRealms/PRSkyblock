package gg.mylittleplanet.skyblock.player.pet;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Entity
@Getter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PlayerPet {
    private @NotNull String impl;
    private @NotNull String type;

    public @NotNull PetImplConfig getImplConfig() {
        return MLPSkyblock.INSTANCE.getPetImplConfigManager().getOrThrow(
                impl,
                () -> new IllegalStateException("No pet impl config found for impl: " + impl)
        );
    }

    public @NotNull PetImplTypeConfig getTypeConfig() {
        return this.getImplConfig().types().get(this.type);
    }

    public @NotNull String getDisplayName() {
        return this.getTypeConfig().item().getDisplay();
    }
}
