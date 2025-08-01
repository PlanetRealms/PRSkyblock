package gg.mylittleplanet.skyblock.planet.settings.config;

import com.google.gson.*;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

// FIXME is the adapter really needed?
// @MLPJsonAdapter(PlanetSettingsConfig.class)
public class PlanetSettingsConfigAdapter implements JsonDeserializer<PlanetSettingsConfig> {

    @Override
    public PlanetSettingsConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();
        final int priority = jsonObject.get("priority").getAsInt();

        final JsonObject settingObject = jsonObject.getAsJsonObject("states");
        final Map<String, PlanetSettingState> settings = new HashMap<>();

        settingObject.entrySet().forEach(entry ->
                settings.put(entry.getKey(), ctx.deserialize(entry.getValue(), PlanetSettingState.class))
        );

        return new PlanetSettingsConfig(priority, settings);
    }
}