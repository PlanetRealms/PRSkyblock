package com.planetrealms.skyblock.gui.adapter;

import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.Set;
import java.util.stream.Collectors;

@PRJsonAdapter(GUIConfig.GUIButton.class)
public class GUIButtonAdapter implements JsonDeserializer<GUIConfig.GUIButton> {

    @Override
    public GUIConfig.GUIButton deserialize(JsonElement element, Type type, JsonDeserializationContext context) {
        final JsonObject object = element.getAsJsonObject();

        final Set<Integer> slots;
        final JsonElement slotElement = object.get("slot");
        if (slotElement.isJsonArray())
            slots = slotElement.getAsJsonArray()
                    .asList()
                    .stream()
                    .map(JsonElement::getAsInt)
                    .collect(Collectors.toSet());
        else
            slots = Set.of(slotElement.getAsInt());

        final ConfigItemBuilder itemBuilder = context.deserialize(object.get("itemBuilder"), ConfigItemBuilder.class);

        return new GUIConfig.GUIButton(slots, itemBuilder);
    }
}
