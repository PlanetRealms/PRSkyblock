package gg.mylittleplanet.skyblock.planet.upgrade.impl.bank;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@MLPJsonAdapter(PlanetBankLimitUpgradeConfig.class)
public class PlanetBankLimitUpgradeConfigAdapter implements JsonDeserializer<PlanetBankLimitUpgradeConfig> {

    @Override
    public PlanetBankLimitUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultBankLimit = jsonObject.get("defaultBankLimit").getAsInt();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final PlanetBankLimitUpgradeConfig config = new PlanetBankLimitUpgradeConfig(defaultBankLimit);
        config.putAll(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetBankLimitUpgrade.class));

        return config;
    }
}
