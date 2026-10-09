package com.planetrealms.skyblock.gui.adapter;

import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.LinkedHashSet;
import java.util.Set;

@PRJsonAdapter(GUIConfig.GUIButton.class)
public class GUIButtonAdapter implements JsonDeserializer<GUIConfig.GUIButton> {

    @Override
    public GUIConfig.GUIButton deserialize(JsonElement element, Type type, JsonDeserializationContext context) {
        final JsonObject object = element.getAsJsonObject();

        final JsonElement slotElement = object.has("slot") ? object.get("slot") : object.get("slots");
        final int[] slotIndices = new GUISlotsAdapter().deserialize(slotElement, int[].class, context);
        final Set<Integer> slots = new LinkedHashSet<>();
        for (int slot : slotIndices)
            slots.add(slot);

        final ConfigItemBuilder itemBuilder = context.deserialize(object.get("itemBuilder"), ConfigItemBuilder.class);

        return new GUIConfig.GUIButton(slots, itemBuilder);
    }
}
