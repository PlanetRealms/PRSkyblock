package gg.mylittleplanet.skyblock.loot.table.requirement.adapter;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.loot.table.requirement.LootRequirement;
import gg.mylittleplanet.skyblock.loot.table.requirement.impl.BiomeLootRequirement;
import gg.mylittleplanet.skyblock.loot.table.requirement.impl.RegionLootRequirement;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;

import java.lang.reflect.Type;
import java.util.Set;
import java.util.stream.Collectors;

@MLPJsonAdapter(value = LootRequirement.class, hierarchy = true)
public class LootRequirementAdapter implements JsonDeserializer<LootRequirement> {
    private final Type biomeNameType = new TypeToken<Set<String>>() {}.getType();

    @Override
    public LootRequirement deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();
        final String requirementType = jsonObject.get("type").getAsString();

        return switch (requirementType.toUpperCase()) {
            case "BIOME" -> {
                final Set<String> biomeNames = context.deserialize(jsonObject.get("biomes"), this.biomeNameType);
                final Set<Biome> biomes = biomeNames.stream()
                        .map(name -> RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME).get(NamespacedKey.fromString(name)))
                        .collect(Collectors.toSet());

                yield new BiomeLootRequirement(biomes);
            }
            case "REGION" -> {
                final String regionName = jsonObject.get("region").getAsString();

                yield new RegionLootRequirement(regionName);
            }
            default -> throw new IllegalStateException("Unexpected value: " + requirementType.toUpperCase());
        };
    }
}
