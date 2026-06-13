package com.planetrealms.skyblock.planet.upgrade.impl.level;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@PRJsonAdapter(PlanetLevelUpgradeConfig.class)
public class PlanetLevelUpgradeConfigAdapter implements JsonDeserializer<PlanetLevelUpgradeConfig> {

    @Override
    public PlanetLevelUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        return new PlanetLevelUpgradeConfig(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetLevelUpgrade.class));
    }
}
