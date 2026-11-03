package com.planetrealms.skyblock.planet.region;

import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.protocol.logging.DebugSourceImpl;

import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRJsonAdapter(PlanetRegionsConfig.class)
public class PlanetRegionsConfigAdapter implements JsonDeserializer<PlanetRegionsConfig> {

    @Override
    public PlanetRegionsConfig deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        final JsonObject object = jsonElement.getAsJsonObject();

        final String startingRegion = object.get("startingRegion").getAsString();
        final String netherRegion = object.get("netherRegion").getAsString();

        final JsonObject mapObject = object.getAsJsonObject("map");
        final Map<String, PlanetRegionConfig> regions = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : mapObject.entrySet()) {
            final String regionName = entry.getKey();
            final String fileName = entry.getValue().getAsString();
            final File file = new File(INSTANCE.getDataFolder(), fileName);
            if (!file.exists()) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_REGIONS,
                        "Region file does not exist: " + fileName
                );
                continue;
            }
            try (var reader = new FileReader(file)) {
                final PlanetRegionConfig region = INSTANCE.getGson().fromJson(reader, PlanetRegionConfig.class);
                regions.put(regionName, region);
            } catch (Exception e) {
                throw new RuntimeException("Failed to read region file: " + fileName, e);
            }
        }

        return new PlanetRegionsConfig(
                startingRegion,
                netherRegion,
                regions
        );
    }
}
