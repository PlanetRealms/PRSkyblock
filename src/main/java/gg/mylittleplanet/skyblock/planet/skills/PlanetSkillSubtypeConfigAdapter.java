package gg.mylittleplanet.skyblock.planet.skills;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.skills.level.PlanetSkillLevel;
import gg.mylittleplanet.skyblock.planet.skills.level.PlanetSkillLevelManager;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

@MLPJsonAdapter(value = PlanetSkillSubtypeConfig.class)
public class PlanetSkillSubtypeConfigAdapter implements JsonDeserializer<PlanetSkillSubtypeConfig> {

    @Override
    public PlanetSkillSubtypeConfig deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject object = jsonElement.getAsJsonObject();

        final int points = object.get("points").getAsInt();
        final ConfigItemBuilder itemStack = context.deserialize(object.get("item"), ConfigItemBuilder.class);
        final PlanetSkillLevelManager levelManager = new PlanetSkillLevelManager() {
            @Override
            protected void fill() {
                for (Map.Entry<String, JsonElement> element : object.get("levels").getAsJsonObject().entrySet()) {
                    final JsonObject levelObject = element.getValue().getAsJsonObject();

                    final int amount = levelObject.get("points").getAsInt();
                    final List<String> actions = levelObject.getAsJsonArray("actions").asList().stream()
                            .map(JsonElement::getAsString)
                            .toList();

                    this.add(Integer.parseInt(element.getKey()), new PlanetSkillLevel(amount, actions));
                }
            }
        };

        return new PlanetSkillSubtypeConfig(points, itemStack, levelManager);
    }

}
