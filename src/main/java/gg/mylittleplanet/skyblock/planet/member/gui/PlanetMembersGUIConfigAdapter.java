package gg.mylittleplanet.skyblock.planet.member.gui;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.time.format.DateTimeFormatter;

@MLPJsonAdapter(PlanetMembersGUIConfig.class)
public class PlanetMembersGUIConfigAdapter implements JsonDeserializer<PlanetMembersGUIConfig> {

    @Override
    public PlanetMembersGUIConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final String title = jsonObject.get("title").getAsString();
        final ConfigItemBuilder memberButton = new ConfigItemBuilder(jsonObject.get("memberButton").getAsJsonObject());
        final ConfigItemBuilder ownerButton = new ConfigItemBuilder(jsonObject.get("ownerButton").getAsJsonObject());
        final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(jsonObject.get("dateFormat").getAsString());

        return new PlanetMembersGUIConfig(title, memberButton, ownerButton, dateFormatter);
    }
}
