package gg.mylittleplanet.skyblock.player.pet;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.config.PetTypeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public class PlayerPet {
    private final @NotNull String type;

    public @NotNull PetTypeConfig getTypeConfig() {
        return MLPSkyblock.INSTANCE.getPetTypeConfigManager().getOrThrow(
                type,
                () -> new IllegalStateException("No pet type config found for type: " + type)
        );
    }
}
