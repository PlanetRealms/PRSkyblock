package com.planetrealms.skyblock.planet.upgrade.impl.fishing;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@PRJsonAdapter(PlanetFishingTimeUpgradeConfig.class)
public class PlanetFishingTimeUpgradeConfigAdapter implements JsonDeserializer<PlanetFishingTimeUpgradeConfig> {

    @Override
    public PlanetFishingTimeUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultMinWaitTicks = jsonObject.get("defaultMinWaitTicks").getAsInt();
        final int defaultMaxWaitTicks = jsonObject.get("defaultMaxWaitTicks").getAsInt();

        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        return new PlanetFishingTimeUpgradeConfig(
                PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetFishingTimeUpgrade.class),
                defaultMinWaitTicks, 
                defaultMaxWaitTicks
        );
    }
}
