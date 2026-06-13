package com.planetrealms.skyblock.menu.config;

import com.google.gson.*;
import com.planetrealms.protocol.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.bukkit.event.inventory.ClickType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@PRJsonAdapter(MenuConfig.MenuItem.class)
public class MenuItemAdapter implements JsonDeserializer<MenuConfig.MenuItem> {

    @Override
    public MenuConfig.MenuItem deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int priority = jsonObject.has("priority") ? jsonObject.get("priority").getAsInt() : 0;
        final int slot = jsonObject.get("slot").getAsInt();
        final ConfigItemBuilder itemBuilder = ctx.deserialize(jsonObject.get("itemBuilder"), ConfigItemBuilder.class);

        final List<ActionRequirement> viewRequirements = this.getActionRequirement(ctx, jsonObject.getAsJsonArray("viewRequirements"));
        final List<ActionRequirement> globalRequirements = this.getActionRequirement(ctx, jsonObject.getAsJsonArray("globalRequirements"));

        final Set<MenuConfig.MenuActionData> actionData = new HashSet<>();

        final JsonArray clickArray = jsonObject.getAsJsonArray("actions");
        if (clickArray != null) {
            for (JsonElement clickElement : clickArray) {
                final JsonObject clickEntry = clickElement.getAsJsonObject();

                final List<ClickType> clickTypes = !clickEntry.has("clickTypes") ?
                        Arrays.stream(ClickType.values()).toList() :
                        clickEntry.getAsJsonArray("clickTypes")
                                .asList()
                                .stream()
                                .map(JsonElement::getAsString)
                                .map(ClickType::valueOf)
                                .toList();

                final List<ActionRequirement> clickRequirements = this.getActionRequirement(
                        ctx,
                        clickEntry.getAsJsonArray("requirements")
                );

                final List<String> actions = clickEntry.getAsJsonArray("actions")
                        .asList()
                        .stream()
                        .map(JsonElement::getAsString)
                        .toList();

                actionData.add(new MenuConfig.MenuActionData(clickTypes, clickRequirements, actions));
            }
        }


        return new MenuConfig.MenuItem(priority, slot, itemBuilder, viewRequirements, globalRequirements, actionData);
    }

    private List<ActionRequirement> getActionRequirement(@NotNull JsonDeserializationContext ctx, @Nullable JsonArray requirementsJson) {
        final List<ActionRequirement> requirements = new ArrayList<>();
        if (requirementsJson != null) {
            for (JsonElement requirementElement : requirementsJson) {
                final JsonObject requirementEntry = requirementElement.getAsJsonObject();
                final String requirementType = requirementEntry.get("type").getAsString();
                final ActionRequirement<?, ?> requirement = ctx.deserialize(requirementEntry, Requirement.class);

                if (requirement == null) {
                    DEBUG_LOGGER.warn(
                            DebugSourceImpl.MENU,
                            "Unknown requirement type: " + requirementType
                    );
                    continue;
                }

                requirements.add(requirement);
            }
        }

        return requirements;
    }
}
