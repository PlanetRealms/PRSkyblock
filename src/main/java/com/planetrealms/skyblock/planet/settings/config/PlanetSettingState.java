package com.planetrealms.skyblock.planet.settings.config;

import com.google.gson.annotations.SerializedName;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record PlanetSettingState(
        @SerializedName("sound") @Nullable PRSound clickSound,
        @SerializedName("item") @NotNull ConfigItemBuilder builder
) {
}
