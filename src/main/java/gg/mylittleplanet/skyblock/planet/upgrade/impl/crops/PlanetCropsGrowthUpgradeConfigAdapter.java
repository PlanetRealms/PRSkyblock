package gg.mylittleplanet.skyblock.planet.upgrade.impl.crops;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@MLPJsonAdapter(PlanetCropsGrowthUpgradeConfig.class)
public class PlanetCropsGrowthUpgradeConfigAdapter implements JsonDeserializer<PlanetCropsGrowthUpgradeConfig> {

    @Override
    public PlanetCropsGrowthUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultTickSpeed = jsonObject.get("defaultTickSpeed").getAsInt();
        final float defaultGrowthMultiplier = jsonObject.get("defaultGrowthMultiplier").getAsFloat();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final PlanetCropsGrowthUpgradeConfig config = new PlanetCropsGrowthUpgradeConfig(defaultTickSpeed, defaultGrowthMultiplier);
        config.putAll(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetCropsGrowthUpgrade.class));

        return config;
    }
}
