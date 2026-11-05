package com.planetrealms.skyblock.setttings.type;

import lombok.Data;
import org.jetbrains.annotations.NotNull;

@Data
public abstract class AbstractSetting<T> implements SettingView<T> {
    private final @NotNull AbstractSettingImpl impl;
    private @NotNull T value;

    public abstract @NotNull String getStringRepresentation();

    /**
     * Convert the setting's wire/display representation back into its typed value.
     * Parsing belongs to the concrete setting, which knows the value type.
     */
    public abstract @NotNull T parseValue(@NotNull String value);

    public void setNextValue() {
        this.setValue(this.getNextValue());
    }

    public void setPreviousValue() {
        this.setValue(this.getPreviousValue());
    }

    public abstract @NotNull T getPreviousValue();
    public abstract @NotNull T getNextValue();
}
