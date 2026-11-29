package com.planetrealms.skyblock.player.tp.data.adapter;

import com.google.gson.*;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportDataType;
import com.planetrealms.skyblock.player.tp.data.impl.RemoteTeleportLocationData;
import com.planetrealms.skyblock.player.tp.data.impl.RemoteTeleportPlanetData;
import com.planetrealms.skyblock.player.tp.data.impl.RemoteTeleportPlayerData;

import java.lang.reflect.Type;
import java.util.UUID;

@PRJsonAdapter(value = RemoteTeleportData.class, hierarchy = true)
public class RemoteTeleportDataAdapter implements JsonSerializer<RemoteTeleportData<?>>, JsonDeserializer<RemoteTeleportData<?>> {

    @Override
    public RemoteTeleportData<?> deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();
        final RemoteTeleportDataType dataType = RemoteTeleportDataType.valueOf(jsonObject.get("type").getAsString());
        final JsonElement target = jsonObject.get("target");

        return switch (dataType) {
            case LOCATION -> {
                final LocationData locationData = context.deserialize(target, LocationData.class);

                yield new RemoteTeleportLocationData(locationData);
            }
            case PLANET -> {
                final UUID planetId = context.deserialize(target, UUID.class);
                final boolean warp = jsonObject.get("warp").getAsBoolean();
                final boolean firstJoin = jsonObject.has("firstJoin") && jsonObject.get("firstJoin").getAsBoolean();

                yield new RemoteTeleportPlanetData(planetId, warp, firstJoin);
            }
            case PLAYER -> {
                final UUID playerId = context.deserialize(target, UUID.class);

                yield new RemoteTeleportPlayerData(playerId);
            }
        };
    }

    @Override
    public JsonElement serialize(RemoteTeleportData<?> remoteTeleportData, Type type, JsonSerializationContext context) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", remoteTeleportData.getDataType().name());

        if (remoteTeleportData instanceof RemoteTeleportLocationData locationData) {
            jsonObject.add("target", context.serialize(locationData.getTarget(), LocationData.class));
        }

        if (remoteTeleportData instanceof RemoteTeleportPlanetData planetData) {
            jsonObject.add("target", context.serialize(planetData.getTarget(), UUID.class));
            jsonObject.addProperty("warp", planetData.isWarp());
            jsonObject.addProperty("firstJoin", planetData.isFirstJoin());
        }

        if (remoteTeleportData instanceof RemoteTeleportPlayerData playerData) {
            jsonObject.add("target", context.serialize(playerData.getTarget(), UUID.class));
        }

        return jsonObject;
    }
}
