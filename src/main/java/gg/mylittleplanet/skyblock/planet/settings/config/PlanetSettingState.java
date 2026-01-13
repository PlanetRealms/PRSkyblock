package gg.mylittleplanet.skyblock.planet.settings.config;

import com.google.gson.annotations.SerializedName;
import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record PlanetSettingState(
        @SerializedName("sound") @Nullable MLPSound clickSound,
        @SerializedName("item") @NotNull ConfigItemBuilder builder
) {
}
