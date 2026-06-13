package com.planetrealms.skyblock.planet.upgrade.impl.bank;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@PRJsonAdapter(PlanetBankLimitUpgradeConfig.class)
public class PlanetBankLimitUpgradeConfigAdapter implements JsonDeserializer<PlanetBankLimitUpgradeConfig> {

    @Override
    public PlanetBankLimitUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultBankLimit = jsonObject.get("defaultBankLimit").getAsInt();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        return new PlanetBankLimitUpgradeConfig(
                PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetBankLimitUpgrade.class),
                defaultBankLimit
        );
    }
}
