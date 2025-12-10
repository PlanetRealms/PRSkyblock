package gg.mylittleplanet.skyblock.planet.upgrade.impl.level;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.util.BoundingBox;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPJsonAdapter(PlanetLevelUpgrade.class)
public class PlanetLevelUpgradeAdapter implements JsonDeserializer<PlanetLevelUpgrade> {

    @Override
    public PlanetLevelUpgrade deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject upgradeJson = json.getAsJsonObject();
        final String schematicFile = upgradeJson.get("schematic").getAsString();
        final File file = new File(INSTANCE.getDataFolder(), schematicFile);
        if (!file.exists())
            throw new JsonParseException("Schematic file does not exist: " + schematicFile);

        Clipboard clipboard;
        final ClipboardFormat format = ClipboardFormats.findByFile(file);
        try (ClipboardReader reader = format.getReader(new FileInputStream(file))) {
            clipboard = reader.read();
        } catch (IOException e) {
            throw new JsonParseException("Failed to read clipboard from file: " + schematicFile, e);
        }

        final BoundingBox boundingBox = ctx.deserialize(
                upgradeJson.get("boundingBox"),
                BoundingBox.class
        );

        final Map<PlanetLevelUpgradeStatus, ConfigItemBuilder> items = ctx.deserialize(
                upgradeJson.get("statusItems"),
                new TypeToken<Map<PlanetLevelUpgradeStatus, ConfigItemBuilder>>() {}.getType()
        );

        final List<PlanetLevelRequirement> requirements = ctx.deserialize(
                upgradeJson.getAsJsonArray("requirements"),
                new TypeToken<List<PlanetLevelRequirement>>() {}.getType()
        );

        final int[] progressRequirements = ctx.deserialize(upgradeJson.get("progressRequirements"), int[].class);
        final float[] progressIntervals = ctx.deserialize(upgradeJson.get("progressIntervals"), float[].class);
        final List<String> actionsForInitiator = upgradeJson.getAsJsonArray("actionsForInitiator").asList().stream()
                .map(JsonElement::getAsString)
                .toList();
        final List<String> actionsForMembers = upgradeJson.getAsJsonArray("actionsForMembers").asList().stream()
                .map(JsonElement::getAsString)
                .toList();

        return new PlanetLevelUpgrade(clipboard, boundingBox, items, requirements, progressRequirements, progressIntervals, actionsForInitiator, actionsForMembers);
    }
}
