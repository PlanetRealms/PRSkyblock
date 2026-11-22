package com.planetrealms.skyblock.planet.region.quest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Validated configuration shared by the tracked requirement families. */
@NotNullByDefault
public record QuestSpec(
        String type,
        String source,
        double amount,
        Aggregation aggregation,
        String distinctBy,
        boolean continuous,
        JsonObject filters,
        Map<Material, Integer> items,
        int exactAny,
        String slots,
        JsonObject json
) {
    public enum Aggregation { COUNT, SUM, DISTINCT, MAX }

    public static QuestSpec parse(JsonObject json) {
        final String type = json.get("type").getAsString();
        final Set<String> allowed = new HashSet<>(Set.of("type", "amount", "filters", "metDescription", "notMetDescription", "notMetActions"));
        switch (type) {
            case "EVENT_COUNT" -> allowed.addAll(Set.of("event", "aggregation", "distinctBy"));
            case "INVENTORY" -> allowed.addAll(Set.of("items", "exactAny", "slots", "mode"));
            case "DISTANCE", "DURATION" -> allowed.add("continuous");
            default -> throw new JsonParseException("Unknown tracked requirement: " + type);
        }
        for (String key : json.keySet())
            if (!allowed.contains(key)) throw new JsonParseException("Unsupported " + type + " option: " + key);
        final String source = type.equals("EVENT_COUNT") ? json.get("event").getAsString() : type;
        QuestSources.fields(source);
        if (type.equals("EVENT_COUNT") && Set.of("INVENTORY", "DISTANCE", "DURATION").contains(source))
            throw new JsonParseException("Use requirement type " + source);
        if (json.has("amount") && (!json.get("amount").isJsonPrimitive() || !json.get("amount").getAsJsonPrimitive().isNumber()))
            throw new JsonParseException("amount must be numeric");
        if (json.has("continuous") && (!json.get("continuous").isJsonPrimitive() || !json.get("continuous").getAsJsonPrimitive().isBoolean()))
            throw new JsonParseException("continuous must be boolean");
        final double amount = json.has("amount") ? json.get("amount").getAsDouble() : 1;
        if (!Double.isFinite(amount) || amount <= 0) throw new JsonParseException("amount must be positive and finite");
        final boolean continuous = json.has("continuous") && json.get("continuous").getAsBoolean();
        final Aggregation aggregation = type.equals("INVENTORY") || continuous
                ? Aggregation.MAX
                : json.has("aggregation") ? Aggregation.valueOf(json.get("aggregation").getAsString()) : Aggregation.SUM;
        if (type.equals("EVENT_COUNT") && aggregation == Aggregation.MAX)
            throw new JsonParseException("EVENT_COUNT supports COUNT, SUM or DISTINCT");
        final String distinctBy = json.has("distinctBy") ? json.get("distinctBy").getAsString() : "";
        if (aggregation == Aggregation.DISTINCT && (!QuestSources.fields(source).contains(distinctBy) || Set.of("effect", "storageEnchantment").contains(distinctBy) || amount != Math.rint(amount)))
            throw new JsonParseException("DISTINCT requires a source field and integer amount");
        if (aggregation != Aggregation.DISTINCT && !distinctBy.isEmpty())
            throw new JsonParseException("distinctBy requires DISTINCT aggregation");
        final JsonObject filters = json.has("filters") ? json.getAsJsonObject("filters").deepCopy() : new JsonObject();
        for (var entry : filters.entrySet()) {
            final JsonElement value = entry.getValue();
            if (value.isJsonArray()) {
                if (value.getAsJsonArray().isEmpty()) throw new JsonParseException("Empty filter: " + entry.getKey());
                for (JsonElement item : value.getAsJsonArray()) QuestSources.validate(source, entry.getKey(), item);
            } else if (value.isJsonObject()) {
                final JsonObject range = value.getAsJsonObject();
                if (range.isEmpty() || !Set.of("min", "max").containsAll(range.keySet()))
                    throw new JsonParseException("Expected min/max range: " + entry.getKey());
                for (JsonElement bound : range.asMap().values()) {
                    if (!bound.isJsonPrimitive() || !bound.getAsJsonPrimitive().isNumber())
                        throw new JsonParseException("Range requires numbers");
                    QuestSources.validate(source, entry.getKey(), bound);
                }
                if (range.has("min") && range.has("max") && range.get("min").getAsDouble() > range.get("max").getAsDouble())
                    throw new JsonParseException("Reversed range: " + entry.getKey());
            } else QuestSources.validate(source, entry.getKey(), value);
        }
        if (aggregation == Aggregation.DISTINCT && filters.has(distinctBy)) {
            final var values = filters.get(distinctBy);
            if (!values.isJsonObject() && amount > (values.isJsonArray() ? values.getAsJsonArray().asList().stream().distinct().count() : 1))
                throw new JsonParseException("DISTINCT amount exceeds the allowed values of " + distinctBy);
        }
        final Map<Material, Integer> items = new HashMap<>();
        if (json.has("items")) {
            for (var entry : json.getAsJsonObject("items").entrySet()) {
                final Material material = Material.valueOf(entry.getKey());
                final int count = entry.getValue().getAsInt();
                if (!material.isItem() || material.isAir() || count <= 0 || entry.getValue().getAsDouble() != count)
                    throw new JsonParseException("Invalid inventory quota: " + entry);
                items.put(material, count);
            }
        }
        final int exactAny = json.has("exactAny") ? json.get("exactAny").getAsInt() : 0;
        if (json.has("exactAny") && (exactAny <= 0 || json.get("exactAny").getAsDouble() != exactAny))
            throw new JsonParseException("exactAny must be a positive integer");
        final String slots = json.has("slots") ? json.get("slots").getAsString() : "CONTENTS";
        if (type.equals("INVENTORY")) {
            if (amount != 1 || (items.isEmpty() == (exactAny <= 0)))
                throw new JsonParseException("INVENTORY requires either items or positive exactAny, and amount 1");
            if (!Set.of("CONTENTS", "STORAGE", "ARMOR", "DOUBLE_CHEST").contains(slots))
                throw new JsonParseException("Unknown inventory slots: " + slots);
            if (!json.has("mode") || !json.get("mode").getAsString().equals("ACHIEVEMENT"))
                throw new JsonParseException("INVENTORY currently requires mode ACHIEVEMENT");
        }
        return new QuestSpec(
                type,
                source,
                amount,
                aggregation,
                distinctBy,
                continuous,
                filters,
                Map.copyOf(items),
                exactAny,
                slots,
                json.deepCopy()
        );
    }

    public boolean matches(Map<String, Object> attributes) {
        for (var entry : this.filters.entrySet()) {
            final Object actual = attributes.get(entry.getKey());
            if (actual == null || !QuestSpec.matchesValue(entry.getValue(), actual)) return false;
        }
        return true;
    }

    private static boolean matchesValue(JsonElement expected, Object actual) {
        if (actual instanceof Set<?> set)
            return set.stream().anyMatch(value -> QuestSpec.matchesValue(expected, value));
        if (expected.isJsonArray())
            return expected.getAsJsonArray().asList().stream().anyMatch(value -> QuestSpec.matchesValue(value, actual));
        if (expected.isJsonObject() && actual instanceof Number number) {
            final JsonObject range = expected.getAsJsonObject();
            return (!range.has("min") || number.doubleValue() >= range.get("min").getAsDouble())
                    && (!range.has("max") || number.doubleValue() <= range.get("max").getAsDouble());
        }
        if (actual instanceof Number number && expected.getAsJsonPrimitive().isNumber())
            return Double.compare(number.doubleValue(), expected.getAsDouble()) == 0;
        return expected.getAsString().equals(actual.toString());
    }

    public boolean matchesInventory(ItemStack[] contents) {
        final Map<Material, Integer> counts = new HashMap<>();
        for (ItemStack item : contents)
            if (item != null && !item.getType().isAir()) counts.merge(item.getType(), item.getAmount(), Integer::sum);
        return this.matchesItems(counts);
    }

    boolean matchesItems(Map<Material, Integer> counts) {
        if (this.exactAny > 0) return counts.containsValue(this.exactAny);
        return this.items.entrySet().stream().allMatch(entry -> counts.getOrDefault(entry.getKey(), 0) >= entry.getValue());
    }
}
