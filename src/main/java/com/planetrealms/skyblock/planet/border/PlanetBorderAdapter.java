package com.planetrealms.skyblock.planet.border;

import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads { "blocks": [[x, z], ...] } as individual border columns.
 */
@PRJsonAdapter(PlanetBorder.class)
public class PlanetBorderAdapter implements JsonDeserializer<PlanetBorder> {

    @Override
    public PlanetBorder deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject object = json.getAsJsonObject();
        final JsonArray positions = object.getAsJsonArray("blocks");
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

        final PlanetBorderItemDisplay itemDisplay = ctx.deserialize(
                object.get("itemDisplay"),
                PlanetBorderItemDisplay.class
        );
        if (itemDisplay == null || itemDisplay.item() == null)
            throw new JsonParseException("Planet border requires an itemDisplay with an item");
        if (itemDisplay.height() <= 0)
            throw new JsonParseException("Planet border itemDisplay height must be positive");

        try {
            return new PlanetBorder(blocks, itemDisplay);
        } catch (IllegalArgumentException e) {
            throw new JsonParseException("Invalid planet border", e);
        }
    }
}
