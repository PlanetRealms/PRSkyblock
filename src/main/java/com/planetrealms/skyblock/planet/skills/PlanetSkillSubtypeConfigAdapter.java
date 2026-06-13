package com.planetrealms.skyblock.planet.skills;

import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.skills.level.PlanetSkillLevel;
import com.planetrealms.skyblock.planet.skills.level.PlanetSkillLevelManager;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.List;
import java.util.stream.Collectors;

@PRJsonAdapter(value = PlanetSkillSubtypeConfig.class)
public class PlanetSkillSubtypeConfigAdapter implements JsonDeserializer<PlanetSkillSubtypeConfig> {

    @Override
    public PlanetSkillSubtypeConfig deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject object = jsonElement.getAsJsonObject();

        final float points = object.get("points").getAsFloat();
        final ConfigItemBuilder itemStack = context.deserialize(object.get("item"), ConfigItemBuilder.class);
        final PlanetSkillLevelManager levelManager = new PlanetSkillLevelManager(
                object.get("levels").getAsJsonObject().entrySet().stream()
                        .collect(Collectors.toMap(
                                entry -> Integer.parseInt(entry.getKey()),
                                entry -> {
                                    final JsonObject levelObject = entry.getValue().getAsJsonObject();
                                    final int amount = levelObject.get("points").getAsInt();
                                    final List<String> actions = levelObject.getAsJsonArray("actions").asList().stream()
                                            .map(JsonElement::getAsString)
                                            .toList();
                                    return new PlanetSkillLevel(amount, actions);
                                }
                        ))
        );

        return new PlanetSkillSubtypeConfig(points, itemStack, levelManager);
    }

}
