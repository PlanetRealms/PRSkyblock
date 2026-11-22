package com.planetrealms.skyblock.planet.settings.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.annotations.JsonAdapter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.Objects;

@NotNullByDefault
public record PlanetSettingsConfig(
        @JsonAdapter(PlanetSettingsConfig.SlotArrayAdapter.class) int[] slot,
        Map<String, PlanetSettingState> states
) {

    public PlanetSettingsConfig {
        slot = Objects.requireNonNullElseGet(slot, () -> new int[0]);
    }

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
