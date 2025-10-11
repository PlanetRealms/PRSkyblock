package gg.mylittleplanet.skyblock.planet.upgrade.impl.fishing;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@MLPJsonAdapter(PlanetFishingTimeUpgradeConfig.class)
public class PlanetFishingTimeUpgradeConfigAdapter implements JsonDeserializer<PlanetFishingTimeUpgradeConfig> {

    @Override
    public PlanetFishingTimeUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultMinWaitTicks = jsonObject.get("defaultMinWaitTicks").getAsInt();
        final int defaultMaxWaitTicks = jsonObject.get("defaultMaxWaitTicks").getAsInt();

        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final PlanetFishingTimeUpgradeConfig config = new PlanetFishingTimeUpgradeConfig(defaultMinWaitTicks, defaultMaxWaitTicks);
        config.putAll(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetFishingTimeUpgrade.class));

        return config;
    }
}
