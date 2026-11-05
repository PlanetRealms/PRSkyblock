package com.planetrealms.skyblock.setttings.type;

import org.jetbrains.annotations.NotNullByDefault;

/**
 * Read-only contract for a setting. Consumers can inspect its current value
 * and available transitions without being able to change the stored state.
 */
@NotNullByDefault
public interface SettingView<T> {
    T getValue();

    T getNextValue();

    T getPreviousValue();

    String getStringRepresentation();
}
