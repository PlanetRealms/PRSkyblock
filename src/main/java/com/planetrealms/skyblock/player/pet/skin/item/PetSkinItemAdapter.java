package com.planetrealms.skyblock.player.pet.skin.item;

import com.google.common.reflect.TypeToken;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.ability.Ability;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.player.pet.skin.slot.PetSkinSlot;
import com.planetrealms.skyblock.player.pet.skin.tier.PetSkinTier;
import com.planetrealms.skyblock.player.pet.skin.tier.PetSkinTierManager;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

@PRJsonAdapter(PetSkinItem.class)
public class PetSkinItemAdapter implements JsonDeserializer<PetSkinItem> {
    @Override
    public PetSkinItem deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();

        final String id = jsonObject.get("id").getAsString();
        final PetSkinSlot slot = ctx.deserialize(jsonObject.get("slot"), PetSkinSlot.class);

        final PetSkinTierManager tierManager = PRSkyblock.INSTANCE.getPetSkinTierManager();
        final String tierName = jsonObject.get("tier").getAsString();
        final PetSkinTier tier = tierManager.get(tierName);
        if (tier == null)
            throw new IllegalArgumentException("Invalid tier name: " + tierName + " for pet skin: " + id);

        final ConfigItemBuilder displayItem = ctx.deserialize(jsonObject.get("displayItem"), ConfigItemBuilder.class);
        final Map<String, ConfigItemBuilder> items = ctx.deserialize(jsonObject.get("items"), new TypeToken<Map<String, ConfigItemBuilder>>() {
        }.getType());

        final List<Ability> abilities = jsonObject.has("abilities")
                ? ctx.deserialize(jsonObject.get("abilities"), new TypeToken<List<Ability>>() {
        }.getType())
                : List.of();

        return new PetSkinItem(id, slot, tier, displayItem, items, abilities);
    }
}
