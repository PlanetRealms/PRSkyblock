package gg.mylittleplanet.skyblock.setttings.type;

import lombok.Data;
import org.jetbrains.annotations.NotNull;

@Data
public abstract class AbstractSetting<T> {
    private final @NotNull AbstractSettingImpl impl;
    private @NotNull T value;

    public abstract @NotNull String getStringRepresentation();
    public abstract void setNextValue();
}
