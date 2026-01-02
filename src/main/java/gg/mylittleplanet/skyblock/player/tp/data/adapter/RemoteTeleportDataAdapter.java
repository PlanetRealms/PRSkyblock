package gg.mylittleplanet.skyblock.player.tp.data.adapter;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportDataType;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportLocationData;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportPlanetData;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportPlayerData;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;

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

                yield new RemoteTeleportPlanetData(planetId);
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
        final RemoteTeleportDataType dataType = remoteTeleportData.getDataType();
        jsonObject.addProperty("type", dataType.name());

        switch (dataType) {
            case PLANET, PLAYER -> jsonObject.add("target", context.serialize(remoteTeleportData.getTarget(), UUID.class));
            case LOCATION -> jsonObject.add("target", context.serialize(remoteTeleportData.getTarget(), LocationData.class));
        }

        return jsonObject;
    }
}
