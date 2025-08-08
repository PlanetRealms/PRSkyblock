package gg.mylittleplanet.skyblock.auction_house.remote.adapters;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.UUID;

@MLPJsonAdapter(value = AuctionHouseItem.class)
public class AuctionHouseItemAdapter implements JsonSerializer<AuctionHouseItem>, JsonDeserializer<AuctionHouseItem> {

    @Override
    public JsonElement serialize(AuctionHouseItem value, Type type, JsonSerializationContext context) {
        final JsonObject json = new JsonObject();
        json.add("auction-id", context.serialize(value.getAuctionId(), UUID.class));
        json.add("seller", context.serialize(value.getSellerId(), UUID.class));
        json.addProperty("price", value.getPrice());
        json.add("item", context.serialize(value.getItemStack(), ItemStack.class));
        json.addProperty("expire-timestamp", value.getExpireTimestamp());

        return json;
    }

    @Override
    public AuctionHouseItem deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject object = jsonElement.getAsJsonObject();

        final UUID auctionId = context.deserialize(object.get("auction-id"), UUID.class);
        final UUID seller = context.deserialize(object.get("seller"), UUID.class);
        final long price = object.get("price").getAsLong();
        final ItemStack itemStack = context.deserialize(object.get("item"), ItemStack.class);
        final long expireTimestamp = object.get("expire-timestamp").getAsLong();

        return new AuctionHouseItem(auctionId, seller, price, itemStack, expireTimestamp);
    }

}
