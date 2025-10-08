package gg.mylittleplanet.skyblock.setttings;

import gg.mylittleplanet.skyblock.setttings.impl.BooleanSettings;
import gg.mylittleplanet.skyblock.setttings.impl.EnumSettings;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingImpl;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class SettingFactory {

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static @NotNull AbstractSetting<?> createSetting(@NotNull AbstractSettingImpl type, @NotNull Object value) {
        return switch (type) {
            case BOOLEAN -> new BooleanSettings((Boolean) value);
            case ENUM -> new EnumSettings((Enum) value, value.getClass());
        };
    }
}
