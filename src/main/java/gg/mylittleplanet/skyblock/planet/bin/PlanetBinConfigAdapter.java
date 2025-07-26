package gg.mylittleplanet.skyblock.planet.bin;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;

import java.lang.reflect.Type;
import java.time.format.DateTimeFormatter;

@MLPJsonAdapter(PlanetBinConfig.class)
public class PlanetBinConfigAdapter implements JsonDeserializer<PlanetBinConfig> {

    @Override
    public PlanetBinConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final float yLevel = jsonObject.get("yLevel").getAsFloat();
        final int itemExpiryMillis = jsonObject.get("itemExpiryMillis").getAsInt();
        final String expiryTimeFormat = jsonObject.get("expiryTimeFormat").getAsString();
        final JsonObject guiJson = jsonObject.getAsJsonObject("gui");

        final DateTimeFormatter expiryTimeFormatter = DateTimeFormatter.ofPattern(expiryTimeFormat);
        final PlanetBinConfig.GUI gui = ctx.deserialize(guiJson, PlanetBinConfig.GUI.class);

        return new PlanetBinConfig(yLevel, itemExpiryMillis, expiryTimeFormatter, gui);
    }
}
