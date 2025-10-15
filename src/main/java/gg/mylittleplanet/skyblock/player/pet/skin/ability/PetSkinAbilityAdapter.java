package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.KillStackedAbility;

import java.lang.reflect.Type;

@MLPJsonAdapter(value = PetSkinAbility.class, hierarchy = true)
public class PetSkinAbilityAdapter implements JsonDeserializer<PetSkinAbility<?>> {

    @Override
    public PetSkinAbility<?> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();
        final String type = jsonObject.get("type").getAsString();
        final float chance = jsonObject.get("chance").getAsFloat() / 100f;

        return switch (type) {
            case "KILL_STACKED" -> {
                final int amount = jsonObject.get("amount").getAsInt();
                yield new KillStackedAbility(chance, amount);
            }
            default -> throw new JsonParseException("Unknown PetSkinAbility type: " + type);
        };
    }
}
