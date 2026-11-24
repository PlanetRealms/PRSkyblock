package com.planetrealms.skyblock.planet.region.quest;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Register integrations before region configuration loads. Never register quest IDs. */
@NotNullByDefault
public final class QuestSources {
    private static final Map<String, Map<String, Consumer<JsonElement>>> SOURCES = new HashMap<>();
    private static final Map<String, Consumer<JsonElement>> COMMON = QuestSources.common();

    private static Map<String, Consumer<JsonElement>> common() {
        final Map<String, Consumer<JsonElement>> fields = new HashMap<>();
        fields.put("region", QuestSources::string);
        fields.put(
                "biome",
                value -> {
                    final var key = NamespacedKey.fromString(value.getAsString());
                    if (key == null || Registry.BIOME.get(key) == null)
                        throw new JsonParseException("Unknown biome: " + value);
                }
        );
        fields.put("environment", value -> World.Environment.valueOf(value.getAsString()));
        fields.put(
                "effect",
                value -> {
                    final var key = NamespacedKey.fromString(value.getAsString());
                    if (key == null || Registry.MOB_EFFECT.get(key) == null)
                        throw new JsonParseException("Unknown potion effect: " + value);
                }
        );
        fields.put("x", QuestSources::number);
        fields.put("y", QuestSources::number);
        fields.put("z", QuestSources::number);
        fields.put("block", value -> Material.valueOf(value.getAsString()));
        fields.put("fireResistance", QuestSources::bool);
        fields.put("freezing", QuestSources::bool);
        return Map.copyOf(fields);
    }

    static {
        final Consumer<JsonElement> material = value -> Material.valueOf(value.getAsString());
        final Consumer<JsonElement> entity = value -> EntityType.valueOf(value.getAsString());
        QuestSources.register(
                "ITEM_CRAFT",
                Map.of("material", material, "dye", value -> DyeColor.valueOf(value.getAsString()), "variant", QuestSources::string)
        );
        QuestSources.register("ITEM_CONSUME", Map.of("material", material));
        QuestSources.register("ITEM_ENCHANT", Map.of("material", material));
        QuestSources.register("ITEM_BREAK", Map.of("material", material));
        QuestSources.register("BLOCK_PLACE", Map.of("material", material));
        QuestSources.register("BLOCK_BREAK", Map.of("material", material, "weapon", material, "silkTouch", QuestSources::bool));
        QuestSources.register("ENTITY_BREED", Map.of("entity", entity, "variant", QuestSources::string));
        QuestSources.register("ENTITY_SHEAR", Map.of("entity", entity, "variant", QuestSources::string));
        QuestSources.register(
                "ENTITY_KILL",
                Map.of(
                        "entity",
                        entity,
                        "weapon",
                        material,
                        "projectile",
                        entity,
                        "storageMaterial",
                        material,
                        "storageEnchantment",
                        QuestSources::enchantment
                )
        );
        QuestSources.register(
                "PLAYER_DAMAGE",
                Map.of("cause", value -> EntityDamageEvent.DamageCause.valueOf(value.getAsString()), "health", QuestSources::number)
        );
        QuestSources.register("XP_GAIN", Map.of());
        QuestSources.register("BUCKET_FILL", Map.of("material", material));
        QuestSources.register("VILLAGER_TRADE", Map.of("material", material, "entity", entity));
        QuestSources.register("TRADE_SPEND", Map.of("material", material, "entity", entity));
        QuestSources.register("TNT_DETONATE", Map.of());
        QuestSources.register("REGION_ENTER", Map.of());
        QuestSources.register("INVENTORY", Map.of());
        QuestSources.register(
                "FISH_CATCH",
                Map.of("material", material, "waterCatch", QuestSources::bool, "variant", QuestSources::string)
        );
        QuestSources.register(
                "ITEM_SMITH",
                Map.of("material", material, "trim", QuestSources::string, "trimMaterial", QuestSources::string)
        );
        QuestSources.register("ENTITY_BUILD", Map.of("entity", entity));
        QuestSources.register("POTION_BREW", Map.of("material", material));
        QuestSources.register("BLOCK_FERTILIZE", Map.of("material", material));
        QuestSources.register(
                "ENTITY_MOUNT_DEATH",
                Map.of("entity", entity, "cause", value -> EntityDamageEvent.DamageCause.valueOf(value.getAsString()))
        );
        QuestSources.register(
                "BUCKET_ENTITY",
                Map.of("entity", entity, "material", material, "variant", QuestSources::string)
        );
        QuestSources.register(
                "DISTANCE",
                Map.of("vehicle", entity, "surface", material, "movement", QuestSources::movement, "vehicleOwner", QuestSources::bool)
        );
        QuestSources.register(
                "DURATION",
                Map.of("vehicle", entity, "surface", material, "movement", QuestSources::movement, "vehicleOwner", QuestSources::bool)
        );
    }

    private QuestSources() {
    }

    public static void register(String name, Map<String, Consumer<JsonElement>> fields) {
        final Map<String, Consumer<JsonElement>> schema = new HashMap<>(COMMON);
        schema.putAll(fields);
        if (SOURCES.putIfAbsent(name, Map.copyOf(schema)) != null)
            throw new IllegalArgumentException("Duplicate quest source: " + name);
    }

    public static Set<String> fields(String source) {
        final var fields = SOURCES.get(source);
        if (fields == null) throw new JsonParseException("Unregistered quest source/integration: " + source);
        return fields.keySet();
    }

    public static void validate(String source, String field, JsonElement value) {
        QuestSources.fields(source);
        final var validator = SOURCES.get(source).get(field);
        if (validator == null) throw new JsonParseException("Unsupported " + source + " filter: " + field);
        try {
            validator.accept(value);
        } catch (RuntimeException exception) {
            throw new JsonParseException("Invalid " + source + "." + field + ": " + value, exception);
        }
    }

    private static void string(JsonElement value) {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString() || value.getAsString().isBlank())
            throw new JsonParseException("Expected nonempty string");
    }

    private static void number(JsonElement value) {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber() || !Double.isFinite(value.getAsDouble()))
            throw new JsonParseException("Expected finite number");
    }

    private static void bool(JsonElement value) {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean())
            throw new JsonParseException("Expected boolean");
    }

    private static void enchantment(JsonElement value) {
        final String[] parts = value.getAsString().split("@", -1);
        if (parts.length != 2 || Registry.ENCHANTMENT.get(NamespacedKey.fromString(parts[0])) == null || Integer.parseInt(parts[1]) <= 0)
            throw new JsonParseException("Expected registered namespace:enchantment@level");
    }

    private static void movement(JsonElement value) {
        if (!Set.of("WALKING", "SWIMMING", "RIDING", "AIRBORNE").contains(value.getAsString()))
            throw new JsonParseException("Unknown movement: " + value);
    }
}
