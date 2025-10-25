package gg.mylittleplanet.skyblock.player.pet;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import gg.mylittleplanet.skyblock.player.pet.skin.SelectedPetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.experimental.UtilityClass;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class PlayerPetFactory {

    /**
     * Get a random pet based on the configured chances.
     * If all chances are zero, a random pet will be selected uniformly.
     *
     * @return A randomly selected PlayerPet instance.
     * @throws IllegalStateException if no pet impl configs are available.
     */
    public static @NotNull PlayerPet getRandomPet() {
        final List<PetImplConfig> configs = MLPSkyblock.INSTANCE.getPetImplConfigManager().getValues();

        if (configs.isEmpty())
            throw new IllegalStateException("No pet impl configs available");

        // Calculate total chance for eligible configs
        final double totalChance = configs.stream()
                .mapToDouble(impl -> impl.chance() / 100)
                .sum();

        if (totalChance <= 0) {
            // If all chances are zero, fall back to a random selection
            final int randomIndex = (int) (Math.random() * configs.size());
            final PetImplConfig config = configs.get(randomIndex);
            return new PlayerPet(config.id(), getRandomTypeConfig(config).typeId());
        }

        // Use cumulative probability approach for selection
        final double randomValue = Math.random() * totalChance;
        double cumulativeChance = 0;

        for (PetImplConfig config : configs) {
            cumulativeChance += (config.chance() / 100);
            if (randomValue <= cumulativeChance)
                return new PlayerPet(config.id(), getRandomTypeConfig(config).typeId());
        }

        // This should theoretically never execute due to floating-point precision
        // Return the last pet as a fallback
        final PetImplConfig firstConfig = configs.getFirst();
        return new PlayerPet(firstConfig.id(), getRandomTypeConfig(firstConfig).typeId());
    }

    private static @NotNull PetImplTypeConfig getRandomTypeConfig(@NotNull PetImplConfig config) {
        final List<PetImplTypeConfig> types = config.types().values().stream().toList();

        if (types.isEmpty())
            throw new IllegalStateException("No pet types available for impl: " + config.id());

        // Calculate total chance for eligible types
        final double totalChance = types.stream()
                .mapToDouble(type -> type.chance() / 100)
                .sum();

        if (totalChance <= 0) {
            // If all chances are zero, fall back to a random selection
            final int randomIndex = (int) (Math.random() * types.size());
            return types.get(randomIndex);
        }

        // Use cumulative probability approach for selection
        final double randomValue = Math.random() * totalChance;
        double cumulativeChance = 0;

        for (PetImplTypeConfig type : types) {
            cumulativeChance += (type.chance() / 100);
            if (randomValue <= cumulativeChance)
                return type;
        }

        // This should theoretically never execute due to floating-point precision
        // Return the last type as a fallback
        return types.getFirst();
    }

    public static @Nullable PlayerPet fromItem(@NotNull ItemStack itemStack) {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        final String petId = PetItem.PDC.ID.getString(itemMeta);
        if (petId == null) return null;

        final String petType = PetItem.PDC.TYPE.getString(itemMeta);
        if (petType == null) return null;

        final PetImplConfig implConfig = MLPSkyblock.INSTANCE.getPetImplConfigManager().get(petId);
        if (implConfig == null) return null;

        final ConcurrentHashMap<PetSkinSlot, SelectedPetSkin> skins = ((ConcurrentHashMap<PetSkinSlot, SelectedPetSkin>) PetItem.PDC.SKINS.get(itemMeta));
        if (skins == null) return null;

        return new PlayerPet(petId, petType, skins);
    }
}
