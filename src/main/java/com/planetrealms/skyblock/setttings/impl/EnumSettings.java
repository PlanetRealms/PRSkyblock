package com.planetrealms.skyblock.setttings.impl;

import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.skyblock.setttings.type.AbstractSettingImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

public class EnumSettings<T extends Enum<T>> extends AbstractSetting<T> {
    @Getter
    private final @NotNull Class<T> enumClass;
    private final T[] enumConstants;

    public EnumSettings(@NotNull T value, @NotNull Class<T> enumClass) {
        super(AbstractSettingImpl.ENUM, value);
        this.enumClass = enumClass;
        this.enumConstants = enumClass.getEnumConstants();
    }

    @Override
    public @NotNull String getStringRepresentation() {
        return this.getValue().toString();
    }

    @Override
    public @NotNull T parseValue(@NotNull String value) {
        for (T option : this.enumConstants) {
            if (option.toString().equals(value))
                return option;
        }
        throw new IllegalArgumentException("Invalid " + enumClass.getSimpleName() + " setting value: " + value);
    }

    @Override
    public @NotNull T getPreviousValue() {
        int currentIndex = this.getValue().ordinal();
        int previousIndex = (currentIndex - 1 + this.enumConstants.length) % this.enumConstants.length;
        return this.enumConstants[previousIndex];
    }

    @Override
    public @NotNull T getNextValue() {
        int currentIndex = this.getValue().ordinal();
        int nextIndex = (currentIndex + 1) % this.enumConstants.length;
        return this.enumConstants[nextIndex];
    }
}
