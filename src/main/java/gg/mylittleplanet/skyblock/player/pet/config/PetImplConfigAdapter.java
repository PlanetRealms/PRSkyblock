package gg.mylittleplanet.skyblock.player.pet.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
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
            final String nametagBone = typeObject.get("nametagBone").getAsString();
            final float typeChance = typeObject.get("chance").getAsFloat();
            final ConfigItemBuilder item = ctx.deserialize(typeObject.get("item"), ConfigItemBuilder.class);
            final List<Ability> abilities = ctx.deserialize(
                    typeObject.getAsJsonArray("abilities"),
                    new TypeToken<List<Ability>>() {}.getType()
            );

            final MLPSound summonSound = typeObject.has("summonSound") ?
                    ctx.deserialize(typeObject.get("summonSound"), MLPSound.class) :
                    null;
            final MLPSound despawnSound = typeObject.has("despawnSound") ?
                    ctx.deserialize(typeObject.get("despawnSound"), MLPSound.class) :
                    null;

            types.put(typeId, new PetImplTypeConfig(typeId, config, model, nametagBone, typeChance, item, abilities, summonSound, despawnSound));
        }

        return config;
    }
}
