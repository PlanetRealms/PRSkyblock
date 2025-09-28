package gg.mylittleplanet.skyblock.planet.settings.config;

import com.google.gson.annotations.SerializedName;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record PlanetSettingState(
        @SerializedName("sound") @Nullable ConfigSound clickSound,
        @SerializedName("setDisplayItem") @NotNull ConfigItemBuilder builder
) {
}
