package gg.mylittleplanet.skyblock.loot.table;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;

import java.lang.reflect.Type;
import java.util.*;

@MLPJsonAdapter(LootTable.class)
public class LootTableAdapter implements JsonDeserializer<LootTable> {

    private final Type rewardType = new TypeToken<Set<LootReward>>() {
    }.getType();

    @Override
    public LootTable deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final String id = jsonObject.get("id").getAsString();
        final Set<LootReward> lootTable = ctx.deserialize(jsonObject.get("rewards"), this.rewardType);

        return new LootTable(id, lootTable);
    }
}
