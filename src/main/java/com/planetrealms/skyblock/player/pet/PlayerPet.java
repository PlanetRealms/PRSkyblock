package com.planetrealms.skyblock.player.pet;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.item.db.TrackedItemData;
import com.planetrealms.skyblock.player.pet.config.PetImplConfig;
import com.planetrealms.skyblock.player.pet.config.PetImplTypeConfig;
import com.planetrealms.skyblock.player.pet.item.PetItem;
import com.planetrealms.skyblock.player.pet.skin.SelectedPetSkin;
import com.planetrealms.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.*;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ConcurrentHashMap;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@Entity
@Getter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@ToString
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
