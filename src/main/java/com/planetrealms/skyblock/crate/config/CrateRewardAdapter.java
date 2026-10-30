package com.planetrealms.skyblock.crate.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;

/**
 * Supports previously generated crate configs with "items": [] while leaving
 * populated rewards to the shared NBT-backed ItemStack[] Gson adapter.
 */
public final class CrateRewardAdapter implements JsonDeserializer<CrateReward> {

    @Override
    public CrateReward deserialize(JsonElement json, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject object = json.getAsJsonObject();
        final String id = object.get("id").getAsString();

        final JsonElement itemsElement = object.get("items");
        final ItemStack[] items;
        if (itemsElement == null || itemsElement.isJsonNull()) {
            items = new ItemStack[0];
        } else if (itemsElement.isJsonArray()) {
            // Old examples used [] for empty inventories, whereas the existing
            // ItemStackArrayAdapter expects an NBT string.
            if (!itemsElement.getAsJsonArray().isEmpty())
                throw new JsonParseException("Crate reward '" + id + "': items must be an NBT string, not a JSON array");
            items = new ItemStack[0];
        } else if (itemsElement.isJsonPrimitive() && itemsElement.getAsJsonPrimitive().isString()) {
            final ItemStack[] loaded = context.deserialize(itemsElement, ItemStack[].class);
            items = loaded == null ? new ItemStack[0] : loaded;
        } else {
            throw new JsonParseException("Crate reward '" + id + "': unsupported items format");
        }

        return new CrateReward(
                id,
                object.get("weight").getAsDouble(),
                object.has("guaranteed") && object.get("guaranteed").getAsBoolean(),
                object.has("uniqueUntilComplete") && object.get("uniqueUntilComplete").getAsBoolean(),
                context.deserialize(object.get("previewItem"), ConfigItemBuilder.class),
                items
        );
    }
}
