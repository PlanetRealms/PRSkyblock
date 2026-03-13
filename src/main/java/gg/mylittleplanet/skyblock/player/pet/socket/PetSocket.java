package gg.mylittleplanet.skyblock.player.pet.socket;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public record PetSocket(
        @NotNull PetSocketConfig config,
        @NotNull List<@NotNull String> appliedShardIds
) {

    public @Nullable ItemStack getRandomLoot() {
        final float random = ThreadLocalRandom.current().nextFloat() * 100; // Random float between 0 and 100
        return config.loot().stream()
                .filter(loot -> loot.chance() >= random)
                .findFirst()
                .map(loot -> {
                    final var skin = MLPSkyblock.INSTANCE.getPetSkinManager().get(loot.skinId());
                    if (skin == null) return null;

                    final var skinItem = skin.getSkinItem(loot.itemId());
                    if (skinItem == null) return null;

                    return skinItem.getItemStack(skin, 1);
                })
                .orElse(null);
    }
}
