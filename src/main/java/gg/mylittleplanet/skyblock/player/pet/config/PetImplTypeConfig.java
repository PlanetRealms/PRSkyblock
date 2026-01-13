package gg.mylittleplanet.skyblock.player.pet.config;

import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public record PetImplTypeConfig(
        @NotNull String typeId,
        @NotNull PetImplConfig implConfig,
        @NotNull String model,
        float chance,
        @NotNull ConfigItemBuilder item,
        @NotNull List<@NotNull Ability> abilities,
        @Nullable MLPSound summonSound,
        @Nullable MLPSound despawnSound
) {

    public @NotNull ItemStack getItemStack() {
        return PetItem.getItem(this);
    }

    public @NotNull String getDisplayName() {
        return Objects.requireNonNull(item.getDisplay(), "Pet item display is null");
    }

    @Override
    public @NotNull String toString() {
        return "PetImplTypeConfig{" +
                "typeId='" + typeId + '\'' +
                ", implConfig=" + implConfig.id() +
                ", model='" + model + '\'' +
                ", chance=" + chance +
                ", item=" + item +
                ", summonSound=" + summonSound +
                ", despawnSound=" + despawnSound +
                '}';
    }
}
