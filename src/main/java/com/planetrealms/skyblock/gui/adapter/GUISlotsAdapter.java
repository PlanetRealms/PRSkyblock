package com.planetrealms.skyblock.gui.adapter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;

/**
 * Accepts either a single slot index or an array of slot indices in GUI configurations.
 * Existing numeric configurations continue to work without migration.
 */
public class GUISlotsAdapter implements JsonDeserializer<int[]> {

    @Override
    public int[] deserialize(JsonElement element, Type type, JsonDeserializationContext context) throws JsonParseException {
        if (element == null || element.isJsonNull())
            throw new JsonParseException("GUI slots must be an integer or an array of integers");

        if (!element.isJsonArray())
            return new int[]{element.getAsInt()};

        final int[] slots = new int[element.getAsJsonArray().size()];
        for (int i = 0; i < slots.length; i++)
            slots[i] = element.getAsJsonArray().get(i).getAsInt();

        return slots;
    }
}
