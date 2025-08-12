package gg.mylittleplanet.skyblock.trade.remote.adapters;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.UUID;

@MLPJsonAdapter(value = RemoteItemStack.class)
public class RemoteItemStackAdapter implements JsonSerializer<RemoteItemStack>, JsonDeserializer<RemoteItemStack> {

    @Override
    public JsonElement serialize(RemoteItemStack value, Type type, JsonSerializationContext context) {
        final JsonObject json = new JsonObject();
        json.add("id", context.serialize(value.uniqueId(), UUID.class));
        json.add("item", context.serialize(value.itemStack(), ItemStack.class));

        return json;
    }

    @Override
    public RemoteItemStack deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject object = jsonElement.getAsJsonObject();

        final UUID uniqueId = context.deserialize(object.get("id"), UUID.class);
        final ItemStack itemStack = context.deserialize(object.get("item"), ItemStack.class);

        return new RemoteItemStack(uniqueId, itemStack);
    }

}
