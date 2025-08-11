package gg.mylittleplanet.skyblock.trade.remote.adapters;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.List;

@MLPJsonAdapter(value = PlayerTrade.class)
public class PlayerTradeAdapter implements JsonSerializer<PlayerTrade>, JsonDeserializer<PlayerTrade> {

    private final Type itemType = new TypeToken<List<ItemStack>>() {}.getType();

    @Override
    public JsonElement serialize(PlayerTrade trade, Type type, JsonSerializationContext context) {
        final JsonObject json = new JsonObject();
        json.add("info", context.serialize(trade.getTargetInfo(), PlayerTradeInfo.class));
        json.add("items", context.serialize(trade.getItems(), this.itemType));
        json.add("remote-items", context.serialize(trade.getRemoteItems(), this.itemType));

        return json;
    }

    @Override
    public PlayerTrade deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject object = jsonElement.getAsJsonObject();

        final PlayerTradeInfo info = context.deserialize(object.get("info"), PlayerTradeInfo.class);
        final List<ItemStack> items = context.deserialize(object.get("items"), this.itemType);
        final List<ItemStack> remoteItems = context.deserialize(object.get("remote-items"), this.itemType);

        return new PlayerTrade(info, items, remoteItems);
    }

}
