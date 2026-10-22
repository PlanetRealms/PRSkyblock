package com.planetrealms.skyblock.gui.adapter;

import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.List;

@PRJsonAdapter(GUIConfig.ButtonMapping.class)
public class GUIButtonMappingAdapter implements JsonSerializer<GUIConfig.ButtonMapping>, JsonDeserializer<GUIConfig.ButtonMapping> {

    @Override
    public GUIConfig.ButtonMapping deserialize(JsonElement element, Type type, JsonDeserializationContext context) {
        final JsonObject object = element.getAsJsonObject();
        final JsonElement itemElement = object.has("itemBuilder") ? object.get("itemBuilder") : object;
        final ConfigItemBuilder itemBuilder = context.deserialize(itemElement, ConfigItemBuilder.class);

        final JsonArray actionsElement = object.getAsJsonArray("actions");
        final List<String> actions = actionsElement == null
                ? List.of()
                : actionsElement.asList().stream().map(JsonElement::getAsString).toList();

        return new GUIConfig.ButtonMapping(itemBuilder, actions);
    }

    @Override
    public JsonElement serialize(GUIConfig.ButtonMapping mapping, Type type, JsonSerializationContext context) {
        final JsonObject object = context.serialize(mapping.itemBuilder(), ConfigItemBuilder.class).getAsJsonObject();
        if (!mapping.actions().isEmpty())
            object.add("actions", context.serialize(mapping.actions()));

        return object;
    }
}
