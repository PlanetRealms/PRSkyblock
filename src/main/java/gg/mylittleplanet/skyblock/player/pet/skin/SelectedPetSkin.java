package gg.mylittleplanet.skyblock.player.pet.skin;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

public record SelectedPetSkin(@NotNull String skinId, @NotNull String skinItemId) {

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class DataType implements PersistentDataType<String, SelectedPetSkin> {
        public static final DataType INSTANCE = new DataType();

        @Override
        public @NotNull Class<String> getPrimitiveType() {
            return String.class;
        }

        @Override
        public @NotNull Class<SelectedPetSkin> getComplexType() {
            return SelectedPetSkin.class;
        }

        @Override
        public @NotNull String toPrimitive(@NotNull SelectedPetSkin complex, @NotNull PersistentDataAdapterContext context) {
            return complex.skinId() + ";" + complex.skinItemId();
        }

        @Override
        public @NotNull SelectedPetSkin fromPrimitive(@NotNull String primitive, @NotNull PersistentDataAdapterContext context) {
            return new SelectedPetSkin(
                    primitive.split(";")[0],
                    primitive.split(";")[1]
            );
        }
    }
}
