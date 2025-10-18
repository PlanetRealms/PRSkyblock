package gg.mylittleplanet.skyblock.planet.points.source;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught.FishCaughtSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;

import java.lang.reflect.Type;
import java.util.Map;

@MLPJsonAdapter(value = PlanetPointsSource.class, hierarchy = true)
public class PlanetPointsSourceAdapter implements JsonSerializer<PlanetPointsSource<?>>, JsonDeserializer<PlanetPointsSource<?>> {
    private final Type mapType = new TypeToken<Map<String, PlayerPointStats>>() {
    }.getType();

    @Override
    public JsonElement serialize(PlanetPointsSource<?> src, Type typeOfSrc, JsonSerializationContext context) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", src.getType().name());

        if (src instanceof AbstractPlanetPointsSource<?,?,?> abstractPlanetPointsSource)
            jsonObject.add("statsMap", context.serialize(abstractPlanetPointsSource.getStatsMap(), mapType));

        return jsonObject;
    }

    @Override
    public PlanetPointsSource<?> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject jsonObject = json.getAsJsonObject();

        final String typeStr = jsonObject.get("type").getAsString();
        final PlanetPointsSourceType type = PlanetPointsSourceType.valueOf(typeStr);

        final Map<String, PlayerPointStats> statsMap = context.deserialize(jsonObject.get("statsMap"), mapType);
        return switch (type) {
            case BLOCKS_BROKEN -> new BlocksBrokenSource(statsMap);
            case ENTITY_KILLS -> new EntityKillsSource(statsMap);
            case CROPS_FARMED -> new CropsFarmedSource(statsMap);
            case FISH_CAUGHT -> new FishCaughtSource(statsMap);
        };
    }
}