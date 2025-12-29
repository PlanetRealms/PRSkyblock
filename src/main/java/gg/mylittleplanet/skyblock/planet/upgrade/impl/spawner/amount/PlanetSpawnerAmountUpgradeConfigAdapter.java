package gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.amount;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@MLPJsonAdapter(PlanetSpawnerAmountUpgradeConfig.class)
public class PlanetSpawnerAmountUpgradeConfigAdapter implements JsonDeserializer<PlanetSpawnerAmountUpgradeConfig> {

    @Override
    public PlanetSpawnerAmountUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultMaxSpawners = jsonObject.get("defaultMaxSpawners").getAsInt();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final PlanetSpawnerAmountUpgradeConfig config = new PlanetSpawnerAmountUpgradeConfig(defaultMaxSpawners);
        config.putAll(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetSpawnerAmountUpgrade.class));

        return config;
    }
}
