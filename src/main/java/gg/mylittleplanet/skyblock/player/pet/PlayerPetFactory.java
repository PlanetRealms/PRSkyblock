package gg.mylittleplanet.skyblock.player.pet;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.item.db.TrackedItemData;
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
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PlayerPetFactory {

    /**
     * Get a random pet based on the configured chances.
     * If all chances are zero, a random pet will be selected uniformly.
     *
     * @return A randomly selected PlayerPet instance.
     * @throws IllegalStateException if no pet impl configs are available.
     */
    public static @NotNull CompletableFuture<@NotNull PlayerPet> getRandomPet(@Nullable UUID originalOwnerId) {
        final List<PetImplConfig> configs = INSTANCE.getPetImplConfigManager().getValues();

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
            return getNewPet(getRandomTypeConfig(config), originalOwnerId);
        }

        // Use cumulative probability approach for selection
        final double randomValue = Math.random() * totalChance;
        double cumulativeChance = 0;

        for (PetImplConfig config : configs) {
            cumulativeChance += (config.chance() / 100);
            if (randomValue <= cumulativeChance)
                return getNewPet(getRandomTypeConfig(config), originalOwnerId);
        }

        // This should theoretically never execute due to floating-point precision
        // Return the last pet as a fallback
        final PetImplConfig firstConfig = configs.getFirst();
        return getNewPet(getRandomTypeConfig(firstConfig), originalOwnerId);
    }

    /**
     * Create a new PlayerPet instance based on the provided type config.
     *
     * @param config The PetImplTypeConfig to create the pet from.
     * @return A new PlayerPet instance with the specified type.
     */
    public static @NotNull CompletableFuture<@NotNull PlayerPet> getNewPet(@NotNull PetImplTypeConfig config, @Nullable UUID originalOwnerId) {
        return CompletableFuture.supplyAsync(() -> {
            final TrackedItemData trackedItemData = INSTANCE.getItemTracker().createNextTrackedItemData(
                    config.implConfig().id() + "_" + config.typeId(),
                    originalOwnerId
            );
            return new PlayerPet(config.implConfig().id(), config.typeId(), trackedItemData);
        });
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

        final PetImplConfig implConfig = INSTANCE.getPetImplConfigManager().get(petId);
        if (implConfig == null) return null;

        final ConcurrentHashMap<PetSkinSlot, SelectedPetSkin> skins = ((ConcurrentHashMap<PetSkinSlot, SelectedPetSkin>) PetItem.PDC.SKINS.get(itemMeta));
        if (skins == null) return null;

        final TrackedItemData trackedItemData = INSTANCE.getItemTracker().readTrackedItemData(itemStack);
        if (trackedItemData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PET,
                    "Failed to read tracked item data from pet item. ItemStack: %s".formatted(itemStack)
            );
            return null;
        }

        return new PlayerPet(petId, petType, skins, trackedItemData);
    }
}
