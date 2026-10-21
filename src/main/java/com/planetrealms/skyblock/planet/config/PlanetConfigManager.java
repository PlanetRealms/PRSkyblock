package com.planetrealms.skyblock.planet.config;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.region.PlanetRegionsConfig;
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
            // FIXME THIS IS NO LONGER VALID!
            final File regionsFile = new File(subFolder, "planet_regions.json");

            try (
                    FileReader configReader = new FileReader(configFile);
                    FileReader regionsReader = new FileReader(regionsFile)
            ) {
                final PlanetConfigFile settings = this.getGson().fromJson(configReader, PlanetConfigFile.class);
                final PlanetRegionsConfig regions = this.getGson().fromJson(regionsReader, PlanetRegionsConfig.class);
                if (settings == null || regions == null)
                    throw new IllegalArgumentException("Missing planet settings or regionsConfig for template: " + subFolder.getName());

                regions.validate();
                final PlanetConfig config = settings.withRegions(regions);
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
