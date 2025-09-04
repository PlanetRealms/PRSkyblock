package gg.mylittleplanet.skyblock.setttings;

import gg.mylittleplanet.skyblock.setttings.impl.BooleanSettings;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingImpl;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class SettingFactory {

    public static @NotNull AbstractSetting<?> createSetting(AbstractSettingImpl type, Object value) {
        return switch (type) {
            case BOOLEAN -> new BooleanSettings((Boolean) value);
        };
    }
}
