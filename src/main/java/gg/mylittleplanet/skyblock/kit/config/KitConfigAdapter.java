
package gg.mylittleplanet.skyblock.kit.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

@MLPJsonAdapter(KitConfig.class)
public class KitConfigAdapter implements JsonSerializer<KitConfig>, JsonDeserializer<KitConfig> {
    private final Type buttonMappingType = new TypeToken<Map<Character, ConfigItemBuilder>>() {
    }.getType();
    private final Type requirementListType = new TypeToken<List<ActionRequirement>>() {
    }.getType();

    @Override
    public JsonElement serialize(KitConfig kitConfig, Type type, JsonSerializationContext ctx) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.add("displayName", ctx.serialize(kitConfig.getDisplayName()));
        jsonObject.add("guiConfig", ctx.serialize(kitConfig.getGuiConfig(), GUIConfig.class));
        jsonObject.addProperty("cooldownMillis", kitConfig.getCooldownMillis());
        jsonObject.add("icon", ctx.serialize(kitConfig.getIcon(), ConfigItemBuilder.class));
        jsonObject.add("items", ctx.serialize(kitConfig.getItems(), ItemStack[].class));
        jsonObject.add("requirements", ctx.serialize(kitConfig.getRequirements(), requirementListType));
        jsonObject.add("actions", ctx.serialize(kitConfig.getActions()));
        return jsonObject;
    }

    @Override
    public KitConfig deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = jsonElement.getAsJsonObject();
        final String displayName = jsonObject.get("displayName").getAsString();
        final GUIConfig guiConfig = ctx.deserialize(jsonObject.get("guiConfig"), GUIConfig.class);
        final long cooldownMillis = jsonObject.get("cooldownMillis").getAsLong();
        final ConfigItemBuilder icon = ctx.deserialize(jsonObject.get("icon"), ConfigItemBuilder.class);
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
                            DebugSourceImpl.KIT,
                            "Unknown requirement type: " + requirementType
                    );
                    continue;
                }

                requirements.add(requirement);
            }
        }

        final List<String> actions = jsonObject.getAsJsonArray("actions").asList().stream()
                .map(JsonElement::getAsString)
                .toList();

        return new KitConfig(displayName, cooldownMillis, icon, items, requirements, actions, guiConfig);
    }
}
