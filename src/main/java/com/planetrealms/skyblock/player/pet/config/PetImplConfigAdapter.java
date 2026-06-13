package com.planetrealms.skyblock.player.pet.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.ability.Ability;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@PRJsonAdapter(PetImplConfig.class)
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

            final PRSound summonSound = typeObject.has("summonSound") ?
                    ctx.deserialize(typeObject.get("summonSound"), PRSound.class) :
                    null;
            final PRSound despawnSound = typeObject.has("despawnSound") ?
                    ctx.deserialize(typeObject.get("despawnSound"), PRSound.class) :
                    null;

            types.put(typeId, new PetImplTypeConfig(typeId, config, model, nametagBone, typeChance, item, abilities, summonSound, despawnSound));
        }

        return config;
    }
}
