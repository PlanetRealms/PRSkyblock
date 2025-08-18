package gg.mylittleplanet.skyblock.planet.points.source;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;

import java.lang.reflect.Type;
import java.util.Map;

@MLPJsonAdapter(value = PlanetPointsSource.class, hierarchy = true)
public class PlanetPointsSourceAdapter<T extends PlanetPointsContext> implements JsonSerializer<PlanetPointsSource<T>>, JsonDeserializer<PlanetPointsSource<T>> {
    private final Type mapType = new TypeToken<Map<String, Integer>>() {
    }.getType();

    @Override
    public JsonElement serialize(PlanetPointsSource<T> src, Type typeOfSrc, JsonSerializationContext context) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", src.getType().name());

        switch (src) {
            case BlocksBrokenSource blocksBrokenSource ->
                    jsonObject.add("blocksBroken", context.serialize(blocksBrokenSource.getBlocksBroken()));
            case EntityKillsSource entityKillsSource ->
                    jsonObject.add("entityKills", context.serialize(entityKillsSource.getEntityKills()));
            case CropsFarmedSource cropsFarmedSource ->
                    jsonObject.add("cropsFarmed", context.serialize(cropsFarmedSource.getCropsFarmed()));
            default -> {
            }
        }

        return jsonObject;
    }

    @Override
    @SuppressWarnings("unchecked")
    public PlanetPointsSource<T> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject jsonObject = json.getAsJsonObject();

        final String typeStr = jsonObject.get("type").getAsString();
        final PlanetPointsSourceType type = PlanetPointsSourceType.valueOf(typeStr);

        switch (type) {
            case BLOCKS_BROKEN -> {
                final Map<String, Integer> dataMap = context.deserialize(jsonObject.get("blocksBroken"), mapType);
                return (PlanetPointsSource<T>) new BlocksBrokenSource(dataMap);
            }
            case ENTITY_KILLS -> {
                final Map<String, Integer> dataMap = context.deserialize(jsonObject.get("entityKills"), mapType);
                return (PlanetPointsSource<T>) new EntityKillsSource(dataMap);
            }
            case CROPS_FARMED -> {
                final Map<String, Integer> dataMap = context.deserialize(jsonObject.get("cropsFarmed"), mapType);
                return (PlanetPointsSource<T>) new CropsFarmedSource(dataMap);
            }
            default -> throw new JsonParseException("Unknown PlanetPointsSourceType: " + type);
        }
    }
}