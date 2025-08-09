package gg.mylittleplanet.skyblock.shop.config;

import com.google.gson.*;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.RequirementFactory;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

@MLPJsonAdapter(ShopConfig.ShopItem.class)
public class ShopItemAdapter implements JsonDeserializer<ShopConfig.ShopItem> {

    @Override
    public ShopConfig.ShopItem deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int slot = jsonObject.get("slot").getAsInt();
        final ConfigItemBuilder itemBuilder = ctx.deserialize(jsonObject.get("itemBuilder"), ConfigItemBuilder.class);
        final List<ActionRequirement> requirements = new ArrayList<>();
        final JsonArray requirementsJson = jsonObject.getAsJsonArray("requirements");
        if (requirementsJson != null) {
            for (JsonElement requirementElement : requirementsJson) {
                final JsonObject requirementEntry = requirementElement.getAsJsonObject();
                final String requirementType = requirementEntry.get("type").getAsString();
                final ActionRequirement<?> requirement = (ActionRequirement<?>) RequirementFactory.createRequirement(
                        requirementType,
                        requirementEntry
                );

                if (requirement == null) {
                    MLPSkyblock.INSTANCE.getLogger().log(Level.WARNING, "Unknown requirement type: " + requirementType);
                    continue;
                }

                requirements.add(requirement);
            }
        }

        final List<String> actions = jsonObject.getAsJsonArray("actions").asList().stream()
                .map(JsonElement::getAsString)
                .toList();

        return new ShopConfig.ShopItem(slot, itemBuilder, requirements, actions);
    }
}
