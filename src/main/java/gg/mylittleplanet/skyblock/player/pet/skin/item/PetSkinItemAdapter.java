package gg.mylittleplanet.skyblock.player.pet.skin.item;

import com.google.common.reflect.TypeToken;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import gg.mylittleplanet.skyblock.player.pet.skin.tier.PetSkinTier;
import gg.mylittleplanet.skyblock.player.pet.skin.tier.PetSkinTierManager;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

@MLPJsonAdapter(PetSkinItem.class)
public class PetSkinItemAdapter implements JsonDeserializer<PetSkinItem> {
    @Override
    public PetSkinItem deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();

        final String id = jsonObject.get("id").getAsString();
        final PetSkinSlot slot = ctx.deserialize(jsonObject.get("slot"), PetSkinSlot.class);

        final PetSkinTierManager tierManager = MLPSkyblock.INSTANCE.getPetSkinTierManager();
        final String tierName = jsonObject.get("tier").getAsString();
        final PetSkinTier tier = tierManager.get(tierName);
        if (tier == null)
            throw new IllegalArgumentException("Invalid tier name: " + tierName + " for pet skin: " + id);

        final ConfigItemBuilder displayItem = ctx.deserialize(jsonObject.get("displayItem"), ConfigItemBuilder.class);
        final Map<String, ConfigItemBuilder> items = ctx.deserialize(jsonObject.get("items"), new TypeToken<Map<String, ConfigItemBuilder>>() {
        }.getType());

        final List<PetSkinAbility> abilities = jsonObject.has("abilities")
                ? ctx.deserialize(jsonObject.get("abilities"), new TypeToken<List<PetSkinAbility>>() {
        }.getType())
                : List.of();

        return new PetSkinItem(id, slot, tier, displayItem, items, abilities);
    }
}
