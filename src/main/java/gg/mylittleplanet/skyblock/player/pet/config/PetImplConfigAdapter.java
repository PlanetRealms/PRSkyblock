package gg.mylittleplanet.skyblock.player.pet.config;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@MLPJsonAdapter(PetImplConfig.class)
public class PetImplConfigAdapter implements JsonDeserializer<PetImplConfig> {
    @Override
    public PetImplConfig deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();

        final String id = jsonObject.get("id").getAsString();
        final float chance = jsonObject.get("chance").getAsFloat();
        final Map<String, PetImplTypeConfig> types = new HashMap<>();

        final PetImplConfig config = new PetImplConfig(id, chance, types);

        final JsonObject typesObject = jsonObject.getAsJsonObject("types");
        for (Map.Entry<String, JsonElement> entry : typesObject.entrySet()) {
            final String typeId = entry.getKey();
            final JsonObject typeObject = entry.getValue().getAsJsonObject();

            final String model = typeObject.get("model").getAsString();
            final float typeChance = typeObject.get("chance").getAsFloat();
            final ConfigItemBuilder item = ctx.deserialize(typeObject.get("item"), ConfigItemBuilder.class);

            types.put(typeId, new PetImplTypeConfig(typeId, config, model, typeChance, item));
        }

        return config;
    }
}
