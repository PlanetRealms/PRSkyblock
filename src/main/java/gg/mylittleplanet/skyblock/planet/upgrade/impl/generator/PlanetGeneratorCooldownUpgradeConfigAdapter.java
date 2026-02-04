package gg.mylittleplanet.skyblock.planet.upgrade.impl.generator;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@MLPJsonAdapter(PlanetGeneratorCooldownUpgradeConfig.class)
public class PlanetGeneratorCooldownUpgradeConfigAdapter implements JsonDeserializer<PlanetGeneratorCooldownUpgradeConfig> {

    @Override
    public PlanetGeneratorCooldownUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final float defaultCooldownMultiplier = jsonObject.get("defaultCooldownMultiplier").getAsFloat();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final PlanetGeneratorCooldownUpgradeConfig config = new PlanetGeneratorCooldownUpgradeConfig(defaultCooldownMultiplier);
        config.putAll(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetGeneratorCooldownUpgrade.class));

        return config;
    }
}
