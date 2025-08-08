package gg.mylittleplanet.skyblock.player.vault;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@MLPJsonAdapter(PlayerVault.class)
public class PlayerVaultsAdapter implements JsonSerializer<PlayerVault>, JsonDeserializer<PlayerVault> {

    @Override
    public JsonElement serialize(PlayerVault playerVault, Type typeOfSrc, JsonSerializationContext ctx) {
        final JsonObject vaultsContents = new JsonObject();

        for (Map.Entry<Integer, ItemStack> entry : playerVault.getContents().entrySet()) {
            final int slot = entry.getKey();
            final ItemStack itemStack = entry.getValue();

            if (itemStack == null || itemStack.getType().isAir())
                continue; // Skip empty slots

            final JsonElement itemJson = ctx.serialize(itemStack, ItemStack.class);
            vaultsContents.add(String.valueOf(slot), itemJson);
        }

        return vaultsContents;
    }

    @Override
    public PlayerVault deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();
        final HashMap<Integer, ItemStack> vaultContents = new HashMap<>();

        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            final int slot = Integer.parseInt(entry.getKey());
            final ItemStack itemStack = ctx.deserialize(entry.getValue(), ItemStack.class);
            vaultContents.put(slot, itemStack);
        }

        return new PlayerVault(vaultContents);
    }
}