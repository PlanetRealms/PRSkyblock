package gg.mylittleplanet.skyblock.planet.config.level;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import org.bukkit.Material;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@MLPJsonAdapter(value = PlanetLevelConfig.class)
public class PlanetLevelConfigAdapter implements JsonDeserializer<PlanetLevelConfig> {

    @Override
    public PlanetLevelConfig deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final Multimap<Integer, Material> levelMap = HashMultimap.create();
        final Map<Material, Integer> materialMap = new HashMap<>();

        final JsonObject rootObject = jsonElement.getAsJsonObject();
        final JsonObject levelsObject = rootObject.getAsJsonObject("levels");
        for (String key : levelsObject.keySet()) {
            final List<String> materials = levelsObject.getAsJsonArray(key)
                    .asList().stream()
                    .map(JsonElement::getAsString)
                    .toList();

            final int level = Integer.parseInt(key);

            for (String materialName : materials) {
                final Material material = Material.getMaterial(materialName);

                levelMap.put(level, material);
                materialMap.put(material, level);
            }
        }

        final List<String> lockedLore = context.deserialize(rootObject.get("lockedLore"), new TypeToken<List<String>>() {
        }.getType());

        return new PlanetLevelConfig(levelMap, materialMap, lockedLore);
    }
}
