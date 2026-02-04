package gg.mylittleplanet.skyblock.planet.upgrade.impl.member;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfigAdapterUtils;

import java.lang.reflect.Type;

@MLPJsonAdapter(PlanetMemberLimitUpgradeConfig.class)
public class PlanetMemberLimitUpgradeConfigAdapter implements JsonDeserializer<PlanetMemberLimitUpgradeConfig> {

    @Override
    public PlanetMemberLimitUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultMemberSize = jsonObject.get("defaultMemberSize").getAsInt();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final PlanetMemberLimitUpgradeConfig config = new PlanetMemberLimitUpgradeConfig(defaultMemberSize);
        config.putAll(PlanetUpgradesConfigAdapterUtils.loadUpgradesFromFiles(mapObject, PlanetMemberLimitUpgrade.class));

        return config;
    }
}
