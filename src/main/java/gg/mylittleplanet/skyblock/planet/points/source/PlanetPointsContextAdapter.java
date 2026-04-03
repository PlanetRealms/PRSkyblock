package gg.mylittleplanet.skyblock.planet.points.source;

import com.google.gson.*;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenContext;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedContext;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsContext;
import gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught.FishCaughtContext;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.lang.reflect.Type;
import java.util.UUID;

@MLPJsonAdapter(PlanetPointsContext.class)
public class PlanetPointsContextAdapter implements JsonSerializer<PlanetPointsContext>, JsonDeserializer<PlanetPointsContext> {

    @Override
    public JsonElement serialize(PlanetPointsContext pointsContext, Type type, JsonSerializationContext context) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", pointsContext.getSourceType().name());
        jsonObject.addProperty("points", pointsContext.getPoints());
        jsonObject.addProperty("amplifiedPoints", pointsContext.getAmplifiedPoints());
        jsonObject.addProperty("count", pointsContext.getCount());

        if (pointsContext instanceof PlanetPlayerPointsContext playerPointsContext) {
            jsonObject.addProperty("playerId", playerPointsContext.getPlayerId().toString());
            jsonObject.addProperty("multiplier", playerPointsContext.getMultiplier());

            switch (pointsContext) {
                case BlocksBrokenContext blocksBrokenContext ->
                        jsonObject.addProperty("material", blocksBrokenContext.getMaterial().name());
                case CropsFarmedContext cropsFarmedContext ->
                        jsonObject.addProperty("material", cropsFarmedContext.getMaterial().name());
                case EntityKillsContext entityKillsContext ->
                        jsonObject.addProperty("entityType", entityKillsContext.getEntityType().name());
                case FishCaughtContext fishCaughtContext ->
                        jsonObject.addProperty("fishType", fishCaughtContext.getFishType().name());
                default -> {}
            }
        }

        return jsonObject;
    }

    @Override
    public PlanetPointsContext deserialize(JsonElement element, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject jsonObject = element.getAsJsonObject();

        final String contextType = jsonObject.get("type").getAsString();
        final float points = jsonObject.get("points").getAsFloat();
        final float amplifiedPoints = jsonObject.get("amplifiedPoints").getAsFloat();
        final int count = jsonObject.get("count").getAsInt();

        final float multiplier = jsonObject.get("multiplier").getAsFloat();

        return switch (contextType) {
            case "BLOCKS_BROKEN" -> {
                final UUID playerId = context.deserialize(jsonObject.get("playerId"), UUID.class);
                final Material material = Material.getMaterial(jsonObject.get("material").getAsString());

                yield new BlocksBrokenContext(points, amplifiedPoints, count, playerId, multiplier, material);
            }
            case "CROPS_FARMED" -> {
                final UUID playerId = context.deserialize(jsonObject.get("playerId"), UUID.class);
                final Material material = Material.getMaterial(jsonObject.get("material").getAsString());

                yield new CropsFarmedContext(points, amplifiedPoints, count, playerId, multiplier, material);
            }
            case "ENTITY_KILLS" -> {
                final UUID playerId = context.deserialize(jsonObject.get("playerId"), UUID.class);
                final EntityType entityType = EntityType.valueOf(jsonObject.get("entityType").getAsString());

                yield new EntityKillsContext(points, amplifiedPoints, count, playerId, multiplier, entityType);
            }
            case "FISH_CAUGHT" -> {
                final UUID playerId = context.deserialize(jsonObject.get("playerId"), UUID.class);
                final Material fishType = Material.getMaterial(jsonObject.get("fishType").getAsString());

                yield new FishCaughtContext(points, amplifiedPoints, count, playerId, multiplier, fishType);
            }
            default -> throw new IllegalStateException("Unexpected value: " + contextType);
        };
    }
}
