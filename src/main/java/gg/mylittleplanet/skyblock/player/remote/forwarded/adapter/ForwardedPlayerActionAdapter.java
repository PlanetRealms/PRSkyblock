package gg.mylittleplanet.skyblock.player.remote.forwarded.adapter;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.player.remote.forwarded.ForwardedActionType;
import gg.mylittleplanet.skyblock.player.remote.forwarded.ForwardedPlayerAction;
import gg.mylittleplanet.skyblock.player.remote.forwarded.impl.ForwardedCreatePlanetAction;
import gg.mylittleplanet.skyblock.player.remote.forwarded.impl.ForwardedPlanetWarpAction;

import java.lang.reflect.Type;
import java.util.UUID;

@MLPJsonAdapter(value = ForwardedPlayerAction.class, hierarchy = true)
public class ForwardedPlayerActionAdapter implements JsonSerializer<ForwardedPlayerAction>, JsonDeserializer<ForwardedPlayerAction> {

    @Override
    public JsonElement serialize(ForwardedPlayerAction src, Type typeOfSrc, JsonSerializationContext ctx) {
        final JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("type", src.getActionType().name());
        if (src instanceof ForwardedCreatePlanetAction action)
            jsonObject.addProperty("requested_template", action.getRequestedTemplate());

        if (src instanceof ForwardedPlanetWarpAction action) {
            jsonObject.addProperty("target_name", action.getTargetName());
            jsonObject.add("planet_id", ctx.serialize(action.getPlanetId(), UUID.class));
        }

        return jsonObject;
    }

    @Override
    public ForwardedPlayerAction deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final ForwardedActionType actionType = ForwardedActionType.valueOf(jsonObject.get("type").getAsString());

        return switch (actionType) {
            case CREATE_PLANET -> {
                final String requestedTemplate = jsonObject.get("requested_template").getAsString();
                yield new ForwardedCreatePlanetAction(requestedTemplate);
            }
            case PLANET_WARP -> {
                final String targetName = jsonObject.get("target_name").getAsString();
                final UUID planetId = ctx.deserialize(jsonObject.get("planet_id"), UUID.class);

                yield new ForwardedPlanetWarpAction(targetName, planetId);
            }
        };
    }
}
