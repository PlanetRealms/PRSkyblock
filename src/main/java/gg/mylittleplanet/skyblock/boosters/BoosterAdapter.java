package gg.mylittleplanet.skyblock.boosters;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;

import java.lang.reflect.Type;
import java.util.UUID;

@MLPJsonAdapter(Booster.class)
public class BoosterAdapter implements JsonSerializer<Booster>, JsonDeserializer<Booster> {

    @Override
    public Booster deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();

        final UUID uuid = context.deserialize(jsonObject.get("uuid"), UUID.class);
        final BoosterType boosterType = context.deserialize(jsonObject.get("type"), BoosterType.class);
        final float multiplier = context.deserialize(jsonObject.get("multiplier"), float.class);
        final long timestamp = context.deserialize(jsonObject.get("timestamp"), long.class);

        return new Booster(uuid, boosterType, multiplier, timestamp);
    }

    @Override
    public JsonElement serialize(Booster booster, Type type, JsonSerializationContext context) {
        final JsonObject jsonObject = new JsonObject();

        jsonObject.add("uuid", context.serialize(booster.getUuid(), UUID.class));
        jsonObject.add("type", context.serialize(booster.getType(), BoosterType.class));
        jsonObject.add("multiplier", context.serialize(booster.getMultiplier(), float.class));
        jsonObject.add("timestamp", context.serialize(booster.getExpireTime(), long.class));

        return jsonObject;
    }

}
