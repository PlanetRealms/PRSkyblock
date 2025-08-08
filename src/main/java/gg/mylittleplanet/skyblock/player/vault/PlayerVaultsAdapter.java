package gg.mylittleplanet.skyblock.player.vault;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@MLPJsonAdapter(PlayerVaults.class)
public class PlayerVaultsAdapter implements JsonSerializer<PlayerVaults>, JsonDeserializer<PlayerVaults> {

    @Override
    public JsonElement serialize(PlayerVaults playerVaults, Type typeOfSrc, JsonSerializationContext context) {
        final JsonObject vaultsContents = new JsonObject();

        for (Map.Entry<Integer, HashMap<Integer, ItemStack>> entry : playerVaults.getVaultsContents().entrySet()) {
            final Integer vaultId = entry.getKey();
            final HashMap<Integer, ItemStack> items = entry.getValue();

            final JsonObject vaultJson = new JsonObject();

            for (Map.Entry<Integer, ItemStack> itemEntry : items.entrySet()) {
                final Integer slot = itemEntry.getKey();
                final ItemStack itemStack = itemEntry.getValue();

                // Serialize the ItemStack to JSON
                final JsonElement itemJson = context.serialize(itemStack, ItemStack.class);
                vaultJson.add(String.valueOf(slot), itemJson);
            }

            vaultsContents.add(String.valueOf(vaultId), vaultJson);
        }

        return vaultsContents;
    }

    @Override
    public PlayerVaults deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (!json.isJsonObject())
            throw new JsonParseException("Expected a JSON object for PlayerVaults");

        final JsonObject vaultsContents = json.getAsJsonObject();
        final HashMap<Integer, HashMap<Integer, ItemStack>> vaults = new HashMap<>();

        for (Map.Entry<String, JsonElement> entry : vaultsContents.entrySet()) {
            final Integer vaultId = Integer.valueOf(entry.getKey());
            final JsonObject vaultJson = entry.getValue().getAsJsonObject();

            final HashMap<Integer, ItemStack> items = new HashMap<>();
            for (Map.Entry<String, JsonElement> itemEntry : vaultJson.entrySet()) {
                final Integer slot = Integer.valueOf(itemEntry.getKey());
                final ItemStack itemStack = context.deserialize(itemEntry.getValue(), ItemStack.class);
                items.put(slot, itemStack);
            }

            vaults.put(vaultId, items);
        }

        return new PlayerVaults(vaults);
    }
}