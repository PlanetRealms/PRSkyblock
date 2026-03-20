package gg.mylittleplanet.skyblock.player.pet.skin.socket;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public record PetSkinSocket(
        @NotNull PetSkinSocketConfig config,
        @NotNull List<@NotNull String> appliedShardIds
) {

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
        final var skin = MLPSkyblock.INSTANCE.getPetSkinManager().get(loot.skinId());
        if (skin == null) return null;
        final var skinItem = skin.getSkinItem(loot.itemId());
        if (skinItem == null) return null;
        return skinItem.getItemStack(skin, 1);
    }

}
