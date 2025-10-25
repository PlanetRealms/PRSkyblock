package gg.mylittleplanet.skyblock.player.pet.item;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.skin.SelectedPetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import gg.mylittleplanet.toolkit.pdc.data.CustomDataType;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PetItem {

    public static @NotNull ItemStack getItem(@NotNull PetImplTypeConfig config) {
        return config.item().clone()
                .setTagResolvers(getSkinPlaceholders(null))
                .builder()
                .pdcKey(PDC.ID, config.implConfig().id())
                .pdcKey(PDC.TYPE, config.typeId())
                .pdcKey(PDC.SKINS, new HashMap<>())
                .hideFlags()
                .build();
    }

    public static @NotNull ItemStack getItem(@NotNull PlayerPet pet) {
        final var config = pet.getTypeConfig();
        return config.item().clone()
                .setTagResolvers(getSkinPlaceholders(pet))
                .builder()
                .pdcKey(PDC.ID, config.implConfig().id())
                .pdcKey(PDC.TYPE, config.typeId())
                .pdcKey(PDC.SKINS, pet.getSkins())
                .hideFlags()
                .build();
    }

    public static TagResolver[] getSkinPlaceholders(@Nullable PlayerPet pet) {
        final TagResolver[] resolvers = new TagResolver[PetSkinSlot.values().length];
        for (PetSkinSlot slot : PetSkinSlot.values()) {
            final String placeholder = "skin_" + slot.name().toLowerCase();
            final SelectedPetSkin skin = pet != null
                    ? pet.getSkins().get(slot)
                    : null;
            final PetSkinItem skinItem = skin != null
                    ? INSTANCE.getPetSkinManager().get(skin.skinId()).getSkinItem(skin.skinItemId())
                    : null;
            final TagResolver.Single single = Placeholder.parsed(
                    placeholder,
                    skinItem != null
                            ? skinItem.getDisplayName()
                            : "None"
            );
            resolvers[slot.getIndex()] = single;
        }
        return resolvers;
    }

    @Getter
    @RequiredArgsConstructor
    public enum PDC implements IPDCKey {
        ID("pet_id", DataType.STRING),
        TYPE("pet_type", DataType.STRING),
        SKINS("pet_skins", DataType.asConcurrentHashMap(
                CustomDataType.enumDataType(PetSkinSlot.class),
                SelectedPetSkin.DataType.INSTANCE
        ));

        private final String key;
        private final PersistentDataType<?, ?> type;
        private final JavaPlugin instance = INSTANCE;
    }
}
