package com.planetrealms.skyblock.planet.settings.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.annotations.JsonAdapter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.Map;

public record PlanetSettingsConfig(
        @JsonAdapter(PlanetSettingsConfig.SlotArrayAdapter.class) int @Nullable [] slot,
        @NotNull Map<@NotNull String, @NotNull PlanetSettingState> states
) {

    static final class SlotArrayAdapter implements JsonDeserializer<int[]> {

        @Override
        public int[] deserialize(JsonElement element, Type type, JsonDeserializationContext context) {
            if (element.isJsonPrimitive()) {
                final int slot = context.deserialize(element, Integer.class);
                return new int[]{slot};
            }

            return context.deserialize(element, int[].class);
        }
    }
}
