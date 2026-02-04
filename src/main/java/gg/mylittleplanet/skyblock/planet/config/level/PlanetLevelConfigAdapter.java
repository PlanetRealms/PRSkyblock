package gg.mylittleplanet.skyblock.planet.config.level;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@MLPJsonAdapter(value = PlanetLevelConfig.class)
public class PlanetLevelConfigAdapter implements JsonDeserializer<PlanetLevelConfig> {

    @Override
    public PlanetLevelConfig deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final Map<Material, Integer> materialMap = new HashMap<>();
        final Map<EntityType, Integer> spawnerMap = new HashMap<>();

        final JsonObject rootObject = jsonElement.getAsJsonObject();
        final JsonObject levelsObject = rootObject.getAsJsonObject("levels");
        for (Map.Entry<String, JsonElement> entry : levelsObject.asMap().entrySet()) {
            final JsonObject object = entry.getValue().getAsJsonObject();
            final int level = Integer.parseInt(entry.getKey());

            final List<Material> materials = object.getAsJsonArray("materials")
                    .asList()
                    .stream()
                    .map(element -> Material.getMaterial(element.getAsString()))
                    .toList();

            final List<EntityType> entities = object.getAsJsonArray("spawners")
                    .asList()
                    .stream()
                    .map(element -> EntityType.valueOf(element.getAsString()))
                    .toList();

            materialMap.putAll(materials.stream()
                    .collect(Collectors.toMap(
                            material -> material,
                            material -> level
                    )));

            spawnerMap.putAll(entities.stream()
                    .collect(Collectors.toMap(
                            entity -> entity,
                            entity -> level
                    )));
        }

        final List<String> lockedLore = context.deserialize(rootObject.get("lockedLore"), new TypeToken<List<String>>() {
        }.getType());

        return new PlanetLevelConfig(materialMap, spawnerMap, lockedLore);
    }
}
