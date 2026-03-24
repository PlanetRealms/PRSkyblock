package gg.mylittleplanet.skyblock.booster.item;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class BoosterItemPDC implements IPDCKey {
    public static final BoosterItemPDC INSTANCE = new BoosterItemPDC();

    private final String key = "mlp_booster";
    private final PersistentDataType<?, ?> type = new DataType();
    private final MLPSkyblock instance = MLPSkyblock.INSTANCE;

    public static class DataType implements PersistentDataType<String, BoosterItem> {

        @Override
        public @NotNull Class<String> getPrimitiveType() {
            return String.class;
        }

        @Override
        public @NotNull Class<BoosterItem> getComplexType() {
            return BoosterItem.class;
        }

        @Override
        public @NotNull String toPrimitive(@NotNull BoosterItem complex, @NotNull PersistentDataAdapterContext context) {
            return MLPSkyblock.INSTANCE.getGson().toJson(complex, BoosterItem.class);
        }

        @Override
        public @NotNull BoosterItem fromPrimitive(@NotNull String primitive, @NotNull PersistentDataAdapterContext context) {
            return MLPSkyblock.INSTANCE.getGson().fromJson(primitive, BoosterItem.class);
        }
    }
}