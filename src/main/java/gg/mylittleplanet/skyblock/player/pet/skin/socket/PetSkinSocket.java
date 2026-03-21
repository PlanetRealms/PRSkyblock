package gg.mylittleplanet.skyblock.player.pet.skin.socket;

import gg.mylittleplanet.skyblock.item.db.TrackedItemData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@AllArgsConstructor
@Getter
public final class PetSkinSocket {
    private final @NotNull PetSkinSocketConfig config;
    private final @NotNull List<@NotNull String> appliedShardIds;
    private final @NotNull TrackedItemData trackedItemData;
    
    public static @NotNull CompletableFuture<@NotNull PetSkinSocket> createNew(@NotNull UUID originalOwner, @NotNull PetSkinSocketConfig config) {
        return CompletableFuture.supplyAsync(() -> {
            final var itemTracker = INSTANCE.getItemTracker();
            final var trackedItemData = itemTracker.createNextTrackedItemData("pet_skin_socket_" + config.id(), originalOwner);
            return new PetSkinSocket(config, new ArrayList<>(), trackedItemData);
        });
    }
    
    public @Nullable ItemStack getRandomLoot() {
        final float random = ThreadLocalRandom.current().nextFloat() * 100; // Random float between 0 and 100

        return config.loot().stream()
                .filter(loot -> loot.chance() >= random)
                .findFirst()
                .map(this::getItemStackForLoot)
                // just get the lowest possible loot
                .orElseGet(() -> {
                    if (config.loot().isEmpty()) return null;
                    final var lootItem = config.loot().getFirst();
                    return this.getItemStackForLoot(lootItem);
                });
    }

    private @Nullable ItemStack getItemStackForLoot(PetSkinSocketConfig.Loot loot) {
        final var skin = INSTANCE.getPetSkinManager().get(loot.skinId());
        if (skin == null) return null;
        final var skinItem = skin.getSkinItem(loot.itemId());
        if (skinItem == null) return null;
        return skinItem.getItemStack(skin, 1);
    }
}
