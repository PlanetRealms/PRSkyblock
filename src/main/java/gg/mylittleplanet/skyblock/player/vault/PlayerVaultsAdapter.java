package gg.mylittleplanet.skyblock.player.vault;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.toolkit.utils.ItemStackUtils;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@MLPJsonAdapter(PlayerVaults.class)
public class PlayerVaultsAdapter implements JsonSerializer<PlayerVaults>, JsonDeserializer<PlayerVaults> {

    @Override
    public JsonElement serialize(PlayerVaults playerVaults, Type typeOfSrc, JsonSerializationContext context) {
        final JsonObject jsonObject = new JsonObject();

        final JsonObject vaultsContents = new JsonObject();

        for (Map.Entry<Integer, ArrayList<ItemStack>> entry : playerVaults.getVaultsContents().entrySet()) {
            final String itemsNbt = ItemStackUtils.toNBTStringArray(entry.getValue().toArray(ItemStack[]::new));
            vaultsContents.addProperty(entry.getKey().toString(), itemsNbt);
        }

        jsonObject.add("vaultsContents", vaultsContents);

        return jsonObject;
    }

    @Override
    public PlayerVaults deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        final JsonObject jsonObject = json.getAsJsonObject();

        final HashMap<Integer, ArrayList<ItemStack>> vaultsContents = new HashMap<>();

        final JsonObject vaultsJson = jsonObject.getAsJsonObject("vaultsContents");

        for (Map.Entry<String, JsonElement> entry : vaultsJson.entrySet()) {
            final Integer vaultIndex = Integer.parseInt(entry.getKey());
            final String itemsNbtString = entry.getValue().getAsString();
            final ItemStack[] items = ItemStackUtils.fromNBTStringArray(itemsNbtString);
            vaultsContents.put(vaultIndex, new ArrayList<>(List.of(items)));
        }

        return new PlayerVaults(vaultsContents);
    }
}