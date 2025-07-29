package gg.mylittleplanet.skyblock.planet.upgrade;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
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

            upgrades.put(level, new PlanetSizeUpgrade(clipboard));
        }

        return new PlanetSizeUpgradeConfig(upgrades);
    }
}
