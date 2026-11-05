package com.planetrealms.skyblock.setttings.type;

import com.planetrealms.skyblock.setttings.impl.BooleanSettings;
import com.planetrealms.skyblock.setttings.impl.EnumSettings;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNullByDefault;

/** Parse the wire representation of an existing setting without exposing mutation. */
@NotNullByDefault
@UtilityClass
public class SettingValues {

    public static Object parse(AbstractSetting<?> setting, String value) {
        if (setting instanceof BooleanSettings) {
            if ("true".equalsIgnoreCase(value))
                return true;
            if ("false".equalsIgnoreCase(value))
                return false;
        } else if (setting instanceof EnumSettings<?> enumSetting) {
            for (Enum<?> option : enumSetting.getEnumClass().getEnumConstants()) {
                if (option.toString().equals(value))
                    return option;
            }
        }

        throw new IllegalArgumentException("Unsupported setting value: " + value);
    }
}
