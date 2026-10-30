
package com.planetrealms.skyblock.kit.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.Requirement;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@PRJsonAdapter(KitConfig.class)
public class KitConfigAdapter implements JsonSerializer<KitConfig>, JsonDeserializer<KitConfig> {
    private final Type requirementListType = new TypeToken<List<ActionRequirement>>() {
    }.getType();

    @Override
    public JsonElement serialize(KitConfig kitConfig, Type type, JsonSerializationContext ctx) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("id", kitConfig.getId());
        jsonObject.addProperty("cooldownMillis", kitConfig.getCooldownMillis());
        jsonObject.add("items", ctx.serialize(kitConfig.getItems(), ItemStack[].class));
        jsonObject.add("requirements", ctx.serialize(kitConfig.getRequirements(), requirementListType));
        jsonObject.add("actions", ctx.serialize(kitConfig.getActions()));
        return jsonObject;
    }

    @Override
    public KitConfig deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();
        
        final String id = jsonObject.get("id").getAsString();
        final long cooldownMillis = jsonObject.get("cooldownMillis").getAsLong();
        final ItemStack[] items =  ctx.deserialize(jsonObject.get("items"), ItemStack[].class);

        final List<ActionRequirement> requirements = new ArrayList<>();
        final JsonArray requirementsJson = jsonObject.getAsJsonArray("requirements");
        if (requirementsJson != null) {
            for (JsonElement requirementElement : requirementsJson) {
                final JsonObject requirementEntry = requirementElement.getAsJsonObject();
                final String requirementType = requirementEntry.get("type").getAsString();
                final ActionRequirement<?, ?> requirement = ctx.deserialize(requirementEntry, Requirement.class);

                if (requirement == null) {
                    DEBUG_LOGGER.warn(
                            DebugSourceImpl.CONFIG,
                            "Unknown requirement type: " + requirementType + " for kit: " + id
                    );
                    continue;
                }

                requirements.add(requirement);
            }
        }

        final List<String> actions = jsonObject.getAsJsonArray("actions").asList().stream()
                .map(JsonElement::getAsString)
                .toList();

        return new KitConfig(id, cooldownMillis, items, requirements, actions);
    }
}
