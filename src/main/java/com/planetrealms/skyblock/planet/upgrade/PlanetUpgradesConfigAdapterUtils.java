package com.planetrealms.skyblock.planet.upgrade;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class PlanetUpgradesConfigAdapterUtils {

    public static <T> @NotNull Map<@NotNull Integer, @NotNull T> loadUpgradesFromFiles(@NotNull JsonObject mapObject, @NotNull Class<T> upgradeClass) {
        final Map<Integer, T> upgrades = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : mapObject.entrySet()) {
            final int level = Integer.parseInt(entry.getKey());
            final String fileName = entry.getValue().getAsString();
            final File file = new File(INSTANCE.getDataFolder(), fileName);
            if (!file.exists()) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_UPGRADES,
                        "Upgrade file does not exist: " + fileName
                );
                continue;
            }
            try (var reader = new FileReader(file)) {
                final T upgrade = INSTANCE.getGson().fromJson(reader, upgradeClass);
                upgrades.put(level, upgrade);
            } catch (Exception e) {
                throw new RuntimeException("Failed to read upgrade file: " + fileName, e);
            }
        }

        return upgrades;
    }
}
