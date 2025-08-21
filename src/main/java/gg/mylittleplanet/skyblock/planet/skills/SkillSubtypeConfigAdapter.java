package gg.mylittleplanet.skyblock.planet.skills;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.skills.level.SkillLevel;
import gg.mylittleplanet.skyblock.planet.skills.level.SkillLevelManager;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

@MLPJsonAdapter(value = SkillSubtypeConfig.class)
public class SkillSubtypeConfigAdapter implements JsonDeserializer<SkillSubtypeConfig> {

    @Override
    public SkillSubtypeConfig deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject object = jsonElement.getAsJsonObject();

        final int points = object.get("points").getAsInt();
        final ConfigItemBuilder itemStack = context.deserialize(object.get("item"), ConfigItemBuilder.class);
        final SkillLevelManager levelManager = new SkillLevelManager() {
            @Override
            protected void fill() {
                for (Map.Entry<String, JsonElement> element : object.get("levels").getAsJsonObject().entrySet()) {
                    final JsonObject levelObject = element.getValue().getAsJsonObject();

                    final int xp = levelObject.get("xp").getAsInt();
                    final List<String> actions = levelObject.getAsJsonArray("actions").asList().stream()
                            .map(JsonElement::getAsString)
                            .toList();

                    this.add(Integer.parseInt(element.getKey()), new SkillLevel(xp, actions));
                }
            }
        };

        return new SkillSubtypeConfig(points, itemStack, levelManager);
    }

}
