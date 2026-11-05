package com.planetrealms.skyblock.setttings.type;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * A detached setting snapshot. The current setting implementations only use
 * immutable Boolean and Enum values, so no mutable settings object escapes.
 */
@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NotNullByDefault
public class ImmutableSettingView<T> implements SettingView<T> {
    T value;
    T nextValue;
    T previousValue;
    String stringRepresentation;

    public static <T> ImmutableSettingView<T> of(AbstractSetting<T> setting) {
        return new ImmutableSettingView<>(
                setting.getValue(),
                setting.getNextValue(),
                setting.getPreviousValue(),
                setting.getStringRepresentation()
        );
    }
}
