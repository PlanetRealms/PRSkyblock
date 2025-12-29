package gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.time;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@MLPJsonAdapter(PlanetSpawnerTimeUpgradeConfig.class)
public class PlanetSpawnerTimeUpgradeConfigAdapter implements JsonDeserializer<PlanetSpawnerTimeUpgradeConfig> {

    @Override
    public PlanetSpawnerTimeUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final float defaultCooldownMultiplier = jsonObject.get("defaultCooldownMultiplier").getAsFloat();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final PlanetSpawnerTimeUpgradeConfig config = new PlanetSpawnerTimeUpgradeConfig(defaultCooldownMultiplier);
        config.putAll(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetSpawnerTimeUpgrade.class));

        return config;
    }
}
