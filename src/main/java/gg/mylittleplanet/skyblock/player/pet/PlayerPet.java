package gg.mylittleplanet.skyblock.player.pet;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkinManager;
import gg.mylittleplanet.skyblock.player.pet.skin.SelectedPetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Entity
@Getter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
// FIXME when the pet is loaded it should invalide all unknown skins, not only in the pet skin guis!
//   needs to work for auction house and all other places as well and should notify player
public class PlayerPet {
    private @NotNull String impl;
    private @NotNull String type;
    private @NotNull Map<@NotNull PetSkinSlot, @NotNull SelectedPetSkin> skins;

    public PlayerPet(@NotNull String impl, @NotNull String type) {
        this.impl = impl;
        this.type = type;
        this.skins = new HashMap<>();
    }

    public @NotNull PetImplConfig getImplConfig() {
        return INSTANCE.getPetImplConfigManager().getOrThrow(
                impl,
                () -> new IllegalStateException("No pet impl config found for impl: " + impl)
        );
    }

    public @NotNull Map<@NotNull PetSkinSlot, @Nullable PetSkinItem> getEquippedSkinItems() {
        final PetSkinManager petSkinManager = INSTANCE.getPetSkinManager();
        final Map<@NotNull PetSkinSlot, @Nullable PetSkinItem> equippedSkinItems = new HashMap<>();

        this.skins.forEach((slot, selectedSkin) -> {
            final PetSkin petSkin = petSkinManager.get(selectedSkin.skinId());
            if (petSkin == null) {
                equippedSkinItems.put(slot, null);
                return;
            }
            final PetSkinItem skinItem = petSkin.getSkinItem(selectedSkin.skinItemId());
            if (skinItem == null) {
                equippedSkinItems.put(slot, null);
                return;
            }
            equippedSkinItems.put(slot, skinItem);
        });
        return equippedSkinItems;
    }

    public @NotNull PetImplTypeConfig getTypeConfig() {
        return this.getImplConfig().types().get(this.type);
    }

    public @NotNull String getDisplayName() {
        return this.getTypeConfig().getDisplayName();
    }
}
