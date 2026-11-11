package com.planetrealms.skyblock.planet.points.source;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import com.planetrealms.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import com.planetrealms.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import com.planetrealms.skyblock.planet.points.source.impl.fish_caught.FishCaughtSource;
import com.planetrealms.skyblock.planet.points.source.impl.items_smelted.ItemsSmeltedSource;
import com.planetrealms.skyblock.planet.points.source.impl.logs_chopped.LogsChoppedSource;
import com.planetrealms.skyblock.planet.points.source.impl.mobs_tamed.MobsTamedSource;
import com.planetrealms.skyblock.planet.points.source.player.PlayerPointStats;

import java.lang.reflect.Type;
import java.util.Map;

@PRJsonAdapter(value = PlanetPointsSource.class, hierarchy = true)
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
            case ITEMS_SMELTED -> new ItemsSmeltedSource(statsMap);
            case MOBS_TAMED -> new MobsTamedSource(statsMap);
            case LOGS_CHOPPED -> new LogsChoppedSource(statsMap);
        };
    }
}