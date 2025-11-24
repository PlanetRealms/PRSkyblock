package gg.mylittleplanet.skyblock.planet.upgrade.impl.level;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@MLPJsonAdapter(PlanetLevelUpgradeConfig.class)
public class PlanetLevelUpgradeConfigAdapter implements JsonDeserializer<PlanetLevelUpgradeConfig> {

    @Override
    public PlanetLevelUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final PlanetLevelUpgradeConfig config = new PlanetLevelUpgradeConfig();
        config.putAll(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetLevelUpgrade.class));

        return config;
    }
}
