package gg.mylittleplanet.skyblock.player.pet;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.item.db.TrackedItemData;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import gg.mylittleplanet.skyblock.player.pet.skin.SelectedPetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ConcurrentHashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Entity
@Getter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PlayerPet {
    private @NotNull String impl;
    private @NotNull String type;
    private @NotNull ConcurrentHashMap<@NotNull PetSkinSlot, @NotNull SelectedPetSkin> skins;
    private @NotNull TrackedItemData trackedItemData;

    public PlayerPet(@NotNull String impl, @NotNull String type, @NotNull TrackedItemData itemData) {
        this.impl = impl;
        this.type = type;
        this.skins = new ConcurrentHashMap<>();
        this.trackedItemData = itemData;
    }

    public @NotNull PetImplConfig getImplConfig() {
        return INSTANCE.getPetImplConfigManager().getOrThrow(
                impl,
                () -> new IllegalStateException("No pet impl config found for impl: " + impl)
        );
    }

    public @NotNull PetImplTypeConfig getTypeConfig() {
        return this.getImplConfig().types().get(this.type);
    }

    public @NotNull String getDisplayName() {
        return this.getTypeConfig().getDisplayName();
    }

    public @NotNull ItemStack getItem() {
        return PetItem.getItem(this);
    }
}
