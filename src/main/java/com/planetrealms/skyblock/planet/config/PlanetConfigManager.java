package com.planetrealms.skyblock.planet.config;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.io.File;
import java.io.FileReader;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Manages the configuration for each planet template.
 * Each planet template has its own folder containing `planet_config.json` and `planet_regions.json`.
 */
public class PlanetConfigManager extends SavingDataMapManager<String, PlanetConfig> {

    public PlanetConfigManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet"),
                PlanetConfig.class,
                false
        );
    }

    @Unmodifiable
    public @NotNull List<@NotNull File> getWorldFolders() {
        final File worldsFolder = new File(this.getFile(), "worlds");
        return Arrays.stream(
                        Objects.requireNonNull(
                                worldsFolder.listFiles(),
                                "Worlds folder does not exist or is not a directory"
                        )
                )
                .filter(File::isDirectory)
                .toList();
    }

    @Override
    public boolean loadAction(boolean createDefault) {
        final List<File> worldFolders = this.getWorldFolders();

        for (File subFolder : worldFolders) {
            final File configFile = new File(subFolder, "planet_config.json");
            final File regionsFile = new File(subFolder, "planet_regions.json");

            try (
                    FileReader configReader = new FileReader(configFile);
                    FileReader regionsReader = new FileReader(regionsFile)
            ) {
                final JsonObject configJson = JsonParser.parseReader(configReader).getAsJsonObject();
                if (configJson.has("regions"))
                    throw new IllegalArgumentException(
                            "Move the regions section to planet_regions.json for template: " + subFolder.getName()
                    );

                final JsonElement regionsJson = JsonParser.parseReader(regionsReader);
                if (!regionsJson.isJsonObject())
                    throw new IllegalArgumentException(
                            "planet_regions.json must contain a JSON object for template: " + subFolder.getName()
                    );

                configJson.add("regions", regionsJson);

                final PlanetConfig config = this.getGson().fromJson(configJson, this.getMapType());
                if (config == null) continue;

                config.regions().validate();
                this.add(subFolder.getName(), config);
            } catch (Exception e) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.CONFIG,
                        "Failed to load planet config for template: " + subFolder.getName(),
                        e
                );
                Bukkit.shutdown();
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean saveAction() {
        throw new UnsupportedOperationException("Saving is not supported for SlotsConfigManager");
    }

    @Override
    public @NotNull Object getSaveObject() {
        throw new UnsupportedOperationException("Saving is not supported for SlotsConfigManager");
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        throw new UnsupportedOperationException("Loading method is already overridden");
    }
}
