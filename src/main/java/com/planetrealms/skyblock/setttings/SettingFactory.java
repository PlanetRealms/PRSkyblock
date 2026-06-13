package com.planetrealms.skyblock.setttings;

import com.planetrealms.skyblock.setttings.impl.BooleanSettings;
import com.planetrealms.skyblock.setttings.impl.EnumSettings;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.skyblock.setttings.type.AbstractSettingImpl;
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
