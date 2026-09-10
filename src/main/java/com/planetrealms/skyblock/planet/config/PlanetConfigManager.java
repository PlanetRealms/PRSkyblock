package com.planetrealms.skyblock.planet.config;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.world.WorldManagerConfig;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Manages the configuration for each planet template.
 * Each planet template has its own folder containing a `planet_config.json` file.
 */
public class PlanetConfigManager extends SavingDataMapManager<String, PlanetConfig> {
    private final List<String> defaultFiles = List.of(
            "upgrades/bank_limit/upgrade1.json",
            "upgrades/bank_limit/upgrade2.json",
            "upgrades/crops_growth/upgrade1.json",
            "upgrades/crops_growth/upgrade2.json",
            "upgrades/generator_cooldown/upgrade1.json",
            "upgrades/generator_cooldown/upgrade2.json",
            "upgrades/member_limit/upgrade1.json",
            "upgrades/member_limit/upgrade2.json",
            "upgrades/level/upgrade1.json",
            "upgrades/level/upgrade2.json",
            "upgrades/spawner_time/upgrade1.json",
            "upgrades/spawner_time/upgrade2.json",
            "upgrades/fishing/upgrade1.json",
            "upgrades/fishing/upgrade2.json",
            "planet_config.json"
    );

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

    @Override
    public boolean loadAction(boolean createDefault) {
        final List<File> folders = WorldManagerConfig.TEMPLATE_WORLD_NAMES.get().stream()
                .map(name -> new File(this.getFile(), name))
                .toList();
        final File folder = this.getFile();

        folder.mkdirs();
        if (createDefault) {
            folders.forEach(folder2 -> {
                if (!folder2.exists()) {
                    folder2.mkdirs();

                    for (String defaultFile : defaultFiles) {
                        final File file = new File(folder2, defaultFile);
                        if (!file.exists()) {
                            file.getParentFile().mkdirs();
                            this.getFileLoader().loadSingleFile(file);
                        }
                    }
                }
            });
        }

        for (File subFolder : folders) {
            final File file = new File(subFolder, "planet_config.json");

            try {
                try (FileReader reader = new FileReader(file)) {
                    final PlanetConfig config = this.getGson().fromJson(reader, this.getMapType());
                    if (config == null) continue;
                    this.add(subFolder.getName(), config);
                }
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
