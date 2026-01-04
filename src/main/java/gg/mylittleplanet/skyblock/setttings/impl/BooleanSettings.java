package gg.mylittleplanet.skyblock.setttings.impl;

import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingImpl;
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
    public @NotNull Boolean getPreviousValue() {
        return !this.getValue();
    }

    @Override
    public @NotNull Boolean getNextValue() {
        return !this.getValue();
    }


}
