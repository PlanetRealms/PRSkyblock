package gg.mylittleplanet.skyblock.player.pet;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.config.PetTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Entity
@Getter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PlayerPet {
    private @NotNull String type;

    public @NotNull PetTypeConfig getTypeConfig() {
        return MLPSkyblock.INSTANCE.getPetTypeConfigManager().getOrThrow(
                type,
                () -> new IllegalStateException("No pet type config found for type: " + type)
        );
    }

    /**
     * Get a random pet based on the configured chances.
     * If all chances are zero, a random pet will be selected uniformly.
     *
     * @return A randomly selected PlayerPet instance.
     * @throws IllegalStateException if no pet type configs are available.
     */
    public static @NotNull PlayerPet getRandomPet() {
        final List<PetTypeConfig> configs = MLPSkyblock.INSTANCE.getPetTypeConfigManager().getValues();

        if (configs.isEmpty())
            throw new IllegalStateException("No pet type configs available");

        // Calculate total chance for eligible configs
        final double totalChance = configs.stream()
                .mapToDouble(PetTypeConfig::chance)
                .sum();

        if (totalChance <= 0) {
            // If all chances are zero, fall back to a random selection
            final int randomIndex = (int) (Math.random() * configs.size());
            return new PlayerPet(configs.get(randomIndex).model());
        }

        // Use cumulative probability approach for selection
        final double randomValue = Math.random() * totalChance;
        double cumulativeChance = 0;

        for (PetTypeConfig config : configs) {
            cumulativeChance += config.chance();
            if (randomValue <= cumulativeChance)
                return new PlayerPet(config.model());
        }

        // This should theoretically never execute due to floating-point precision
        // Return the last pet as a fallback
        final PetTypeConfig lastConfig = configs.getLast();
        return new PlayerPet(lastConfig.model());
    }

    public static @Nullable PlayerPet fromItem(@NotNull ItemStack itemStack) {
        final String petId = PetItem.PDC.INSTANCE.getString(itemStack.getItemMeta());
        if (petId == null) return null;

        final PetTypeConfig typeConfig = MLPSkyblock.INSTANCE.getPetTypeConfigManager().get(petId);
        if (typeConfig == null) return null;

        return new PlayerPet(typeConfig.model());
    }
}
