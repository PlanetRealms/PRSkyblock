package gg.mylittleplanet.skyblock.planet.upgrade.impl.size;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@MLPJsonAdapter(PlanetSizeUpgradeConfig.class)
public class PlanetSizeUpgradeConfigAdapter implements JsonDeserializer<PlanetSizeUpgradeConfig> {

    @Override
    public PlanetSizeUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final PlanetSizeUpgradeConfig config = new PlanetSizeUpgradeConfig();
        config.putAll(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetSizeUpgrade.class));

        return config;
    }
}
