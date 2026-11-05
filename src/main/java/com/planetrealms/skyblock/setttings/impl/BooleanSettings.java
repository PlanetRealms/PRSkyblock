package com.planetrealms.skyblock.setttings.impl;

import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.skyblock.setttings.type.AbstractSettingImpl;
import org.jetbrains.annotations.NotNull;

public class BooleanSettings extends AbstractSetting<Boolean> {

    public BooleanSettings(@NotNull Boolean value) {
        super(AbstractSettingImpl.BOOLEAN, value);
    }

    @Override
    public @NotNull String getStringRepresentation() {
        return this.getValue().toString();
    }

    @Override
    public @NotNull Boolean parseValue(@NotNull String value) {
        if ("true".equalsIgnoreCase(value))
            return true;
        if ("false".equalsIgnoreCase(value))
            return false;

        throw new IllegalArgumentException("Invalid boolean setting value: " + value);
    }

    @Override
    public @NotNull Boolean getPreviousValue() {
        return !this.getValue();
    }

    @Override
    public @NotNull Boolean getNextValue() {
        return !this.getValue();
    }


}
