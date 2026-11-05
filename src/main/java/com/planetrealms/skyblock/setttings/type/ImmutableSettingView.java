package com.planetrealms.skyblock.setttings.type;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * A detached setting snapshot. The current setting implementations only use
 * immutable Boolean and Enum values, so no mutable settings object escapes.
 */
@NotNullByDefault
public record ImmutableSettingView<T>(
        T value,
        T nextValue,
        T previousValue,
        String stringRepresentation
) implements SettingView<T> {

    public static <T> ImmutableSettingView<T> of(AbstractSetting<T> setting) {
        return new ImmutableSettingView<>(
                setting.getValue(),
                setting.getNextValue(),
                setting.getPreviousValue(),
                setting.getStringRepresentation()
        );
    }

    @Override
    public T getValue() {
        return value;
    }

    @Override
    public T getNextValue() {
        return nextValue;
    }

    @Override
    public T getPreviousValue() {
        return previousValue;
    }

    @Override
    public String getStringRepresentation() {
        return stringRepresentation;
    }
}
