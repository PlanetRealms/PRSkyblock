package gg.mylittleplanet.skyblock.player.tp.data.adapter;

import com.google.gson.*;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportDataType;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportLocationData;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportPlanetData;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportPlayerData;

import java.lang.reflect.Type;
import java.util.UUID;

@MLPJsonAdapter(value = RemoteTeleportData.class, hierarchy = true)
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

                yield new RemoteTeleportPlanetData(planetId, warp);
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
        }

        if (remoteTeleportData instanceof RemoteTeleportPlayerData playerData) {
            jsonObject.add("target", context.serialize(playerData.getTarget(), UUID.class));
        }

        return jsonObject;
    }
}
