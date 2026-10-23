package com.planetrealms.skyblock.player.glow.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import org.bukkit.ChatColor;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@PRJsonAdapter(GlowConfig.class)
public class GlowConfigAdapter implements JsonDeserializer<GlowConfig> {

    @Override
    public GlowConfig deserialize(JsonElement json, Type type, JsonDeserializationContext context) throws JsonParseException {
        try {
            final JsonObject object = json.getAsJsonObject();
            final int durationTicks = object.get("durationTicks").getAsInt();
            final List<GlowKeyframe> keyframes = new ArrayList<>();

            for (JsonElement element : object.getAsJsonArray("keyframes")) {
                final JsonObject frame = element.getAsJsonObject();
                final int tick = frame.get("tick").getAsInt();
                final String colorName = frame.get("color").getAsString().toUpperCase(Locale.ROOT);
                final ChatColor color = colorName.equals("NONE") ? null : ChatColor.valueOf(colorName);
                keyframes.add(new GlowKeyframe(tick, color));
            }

            return new GlowConfig(durationTicks, keyframes);
        } catch (IllegalArgumentException | IllegalStateException | NullPointerException exception) {
            throw new JsonParseException("Invalid glow animation configuration: " + exception.getMessage(), exception);
        }
    }
}
