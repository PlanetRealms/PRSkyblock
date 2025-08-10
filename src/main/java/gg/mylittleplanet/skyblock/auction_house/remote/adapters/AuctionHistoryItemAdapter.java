package gg.mylittleplanet.skyblock.auction_house.remote.adapters;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryItem;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.UUID;

@MLPJsonAdapter(value = AuctionHistoryItem.class)
public class AuctionHistoryItemAdapter implements JsonSerializer<AuctionHistoryItem>, JsonDeserializer<AuctionHistoryItem> {

    @Override
    public JsonElement serialize(AuctionHistoryItem value, Type type, JsonSerializationContext context) {
        final JsonObject json = new JsonObject();
        json.add("auction-id", context.serialize(value.getAuctionId(), UUID.class));
        json.add("seller", context.serialize(value.getSellerId(), UUID.class));
        json.add("buyer", context.serialize(value.getBuyerId(), UUID.class));
        json.addProperty("price", value.getPrice());
        json.add("item", context.serialize(value.getItemStack(), ItemStack.class));
        json.addProperty("sold-timestamp", value.getSoldTimestamp());

        return json;
    }

    @Override
    public AuctionHistoryItem deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject object = jsonElement.getAsJsonObject();

        final UUID auctionId = context.deserialize(object.get("auction-id"), UUID.class);
        final UUID seller = context.deserialize(object.get("seller"), UUID.class);
        final UUID buyer = context.deserialize(object.get("buyer"), UUID.class);
        final long price = object.get("price").getAsLong();
        final ItemStack itemStack = context.deserialize(object.get("item"), ItemStack.class);
        final long soldTimestamp = object.get("sold-timestamp").getAsLong();

        return new AuctionHistoryItem(auctionId, seller, buyer, price, itemStack, soldTimestamp);
    }

}
