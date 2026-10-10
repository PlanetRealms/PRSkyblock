package com.planetrealms.skyblock.planet.border;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonObject;
import com.planetrealms.protocol.annotation.PRJsonAdapter;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/** Reads { "blocks": [[x, z], ...] } as individual border columns. */
@PRJsonAdapter(PlanetBorder.class)
public class PlanetBorderAdapter implements JsonDeserializer<PlanetBorder> {

    @Override
    public PlanetBorder deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject borderJson = json.getAsJsonObject();
        final JsonArray positions = borderJson.getAsJsonArray("blocks");
        if (positions == null)
            throw new JsonParseException("Planet border needs a 'blocks' array");

        final List<PlanetBorder.BlockPosition> blocks = new ArrayList<>(positions.size());
        for (final JsonElement element : positions) {
            final JsonArray position = element.getAsJsonArray();
            if (position.size() != 2)
                throw new JsonParseException("Expected [x, z] for each border block");

            blocks.add(new PlanetBorder.BlockPosition(
                    position.get(0).getAsInt(),
                    position.get(1).getAsInt()
            ));
        }

        try {
            final PlanetBorderVisuals visuals = PlanetBorderVisuals.fromJson(
                    borderJson.has("visuals") ? borderJson.getAsJsonObject("visuals") : null,
                    ctx
            );
            return new PlanetBorder(blocks, visuals);
        } catch (IllegalArgumentException e) {
            throw new JsonParseException("Invalid planet border", e);
        }
    }
}
