package gg.mylittleplanet.skyblock.player.pet.item;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.item.db.TrackedItemData;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.skin.SelectedPetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import gg.mylittleplanet.toolkit.item.UnstackableItem;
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

import java.util.ArrayList;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PetItem {

    public static @NotNull ItemStack getItem(@NotNull PlayerPet pet) {
        final var config = pet.getTypeConfig();
        final var item = config.item().clone()
                .setTagResolvers(getSkinPlaceholders(pet))
                .builder()
                .pdcKey(PDC.ID, config.implConfig().id())
                .pdcKey(PDC.TYPE, config.typeId())
                .pdcKey(PDC.SKINS, pet.getSkins())
                .hideFlags()
                .build();
        INSTANCE.getItemTracker().stampItem(item, pet.getTrackedItemData());
        UnstackableItem.makeUnstackable(item);
        return item;
    }

    public static @NotNull TagResolver @NotNull [] getSkinPlaceholders(@NotNull PlayerPet pet) {
        final List<TagResolver> resolvers = new ArrayList<>();
        
        // pet skins
        for (PetSkinSlot slot : PetSkinSlot.values()) {
            final String placeholder = "skin_" + slot.name().toLowerCase();
            final SelectedPetSkin skin = pet.getSkins().get(slot);
            final PetSkinItem skinItem = skin != null
                    ? INSTANCE.getPetSkinManager().get(skin.skinId()).getSkinItem(skin.skinItemId())
                    : null;
            final TagResolver.Single single = Placeholder.parsed(
                    placeholder,
                    skinItem != null
                            ? skinItem.getDisplayName()
                            : "None"
            );
            resolvers.add(single);
        }

        // sequence num
        final TrackedItemData trackedItemData = pet.getTrackedItemData();
        resolvers.add(Placeholder.parsed("sequence", String.valueOf(trackedItemData.getSequenceNumber())));

        return resolvers.toArray(TagResolver[]::new);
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
