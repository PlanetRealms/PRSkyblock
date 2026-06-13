package com.planetrealms.skyblock.planet.upgrade.impl.spawner.amount;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@PRJsonAdapter(PlanetSpawnerAmountUpgradeConfig.class)
public class PlanetSpawnerAmountUpgradeConfigAdapter implements JsonDeserializer<PlanetSpawnerAmountUpgradeConfig> {

    @Override
    public PlanetSpawnerAmountUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultMaxSpawners = jsonObject.get("defaultMaxSpawners").getAsInt();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        return new PlanetSpawnerAmountUpgradeConfig(
                PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetSpawnerAmountUpgrade.class),
                defaultMaxSpawners
        );
    }
}
