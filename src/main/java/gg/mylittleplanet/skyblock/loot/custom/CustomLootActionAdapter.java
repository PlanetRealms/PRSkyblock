package gg.mylittleplanet.skyblock.loot.custom;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.loot.event.LootDropEvent;
import gg.mylittleplanet.skyblock.loot.table.LootTable;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPJsonAdapter(CustomLootAction.class)
public class CustomLootActionAdapter implements JsonDeserializer<CustomLootAction> {

    private final Type tableType = new TypeToken<Map<String, String>>() {
    }.getType();

    @Override
    public CustomLootAction deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final LootDropEvent.DropCause dropCause = LootDropEvent.DropCause.valueOf(jsonObject.get("dropCause").getAsString());
        final Map<String, String> lootTableAsString = ctx.deserialize(jsonObject.get("lootTables"), tableType);
        final Map<String, LootTable> lootTables = lootTableAsString.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> INSTANCE.getLootTableManager().getOrThrow(entry.getValue())
                ));

        return new CustomLootAction(dropCause, lootTables);
    }
}
