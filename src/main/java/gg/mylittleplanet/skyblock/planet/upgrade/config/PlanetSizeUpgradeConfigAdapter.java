package gg.mylittleplanet.skyblock.planet.upgrade.config;

import com.google.gson.*;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.RequirementFactory;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

@MLPJsonAdapter(PlanetSizeUpgradeConfig.class)
public class PlanetSizeUpgradeConfigAdapter implements JsonDeserializer<PlanetSizeUpgradeConfig> {
    private static final File MAIN_FILE = MLPSkyblock.INSTANCE.getDataFolder();

    @Override
    public PlanetSizeUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final Map<Integer, PlanetSizeUpgrade> upgrades = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            final int level = Integer.parseInt(entry.getKey());
            final JsonObject upgradeJson = entry.getValue().getAsJsonObject();
            final String schematicFile = upgradeJson.get("schematicFile").getAsString();
            final File file = new File(MAIN_FILE, schematicFile);
            if (!file.exists()) {
                MLPSkyblock.INSTANCE.getLogger().log(Level.SEVERE, "Schematic file does not exist: " + schematicFile);
                continue;
            }

            Clipboard clipboard;
            final ClipboardFormat format = ClipboardFormats.findByFile(file);
            try (ClipboardReader reader = format.getReader(new FileInputStream(file))) {
                clipboard = reader.read();
            } catch (IOException e) {
                MLPSkyblock.INSTANCE.getLogger().log(Level.SEVERE, "Failed to read clipboard from file: " + schematicFile, e);
                continue;
            }

            final ConfigItemBuilder itemBuilder = ctx.deserialize(
                    upgradeJson.get("itemBuilder"),
                    ConfigItemBuilder.class
            );

            final List<ActionRequirement> requirements = new ArrayList<>();
            final JsonArray requirementsJson = upgradeJson.getAsJsonArray("requirements");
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

            final List<String> actionsForInitiator = upgradeJson.getAsJsonArray("actionsForInitiator").asList().stream()
                    .map(JsonElement::getAsString)
                    .toList();
            final List<String> actionsForMembers = upgradeJson.getAsJsonArray("actionsForMembers").asList().stream()
                    .map(JsonElement::getAsString)
                    .toList();

            upgrades.put(level, new PlanetSizeUpgrade(clipboard, itemBuilder, requirements, actionsForInitiator, actionsForMembers));
        }

        return new PlanetSizeUpgradeConfig(upgrades);
    }
}
