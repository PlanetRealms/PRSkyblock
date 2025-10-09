package gg.mylittleplanet.skyblock.setttings.impl;

import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingImpl;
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
    public void setNextValue() {
        int currentIndex = this.getValue().ordinal();
        int nextIndex = (currentIndex + 1) % this.enumConstants.length;
        this.setValue(this.enumConstants[nextIndex]);
    }
}
