package gg.mylittleplanet.skyblock.planet.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.data.SavingDataMapManager;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public class PlanetConfigManager extends SavingDataMapManager<String, PlanetConfig> {

    public PlanetConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin,
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet"),
                new TypeToken<Map<String, PlanetConfig>>() {
                }.getType()
        );
    }

    @Override
    public boolean loadAction(boolean createDefault) {
        final List<File> folders = WorldManagerConfig.TEMPLATE_WORLD_NAMES.getValue().stream()
                .map(name -> new File(this.getFile(), name))
                .toList();
        final File folder = this.getFile();
        if (!folder.exists()) {
            folder.mkdirs();
            if (createDefault) {
                folders.forEach(folder2 -> {
                    if (!folder2.exists())
                        folder2.mkdirs();
                    FileLoader.loadSingleFile(this.getPlugin(), new File(folder2, "/planet_config.json"));
                });
            }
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
                this.getPlugin().getLogger().log(Level.SEVERE, "Failed to load " + file.getPath(), e);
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
