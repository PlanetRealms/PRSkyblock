package gg.mylittleplanet.skyblock.shop.config;

import com.google.gson.Gson;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.data.SavingDataMapManager;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.util.List;
import java.util.logging.Level;

public class ShopConfigManager extends SavingDataMapManager<String, ShopConfig> {
    private static final List<String> DEFAULT_FILES = List.of(
            "star_shop.json",
            "xp_shop.json"
    );
    
    public ShopConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin,
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "shops"),
                PlanetConfig.class
        );
    }

    @Override
    public boolean loadAction(boolean createDefault) {
        final File folder = this.getFile();
        if (!folder.exists()) {
            folder.mkdirs();
            if (createDefault) {
                DEFAULT_FILES.forEach(fileName ->
                        FileLoader.loadSingleFile(this.getPlugin(), new File(folder, fileName))
                );
            }
        }

        // only json files
        final File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return true;

        for (File file : files) {
            try {
                final String name = file.getName().replace(".json", "");
                try (FileReader reader = new FileReader(file)) {
                    final ShopConfig shopConfig = this.getGson().fromJson(reader, ShopConfig.class);
                    if (shopConfig == null) continue;
                    this.add(name, shopConfig);
                }
            } catch (Exception e) {
                this.getPlugin().getLogger().log(Level.SEVERE, "Failed to load " + file.getPath(), e);
            }
        }

        return true;
    }

    @Override
    public boolean saveAction() {
        throw new UnsupportedOperationException("Saving is not supported for ShopConfigManager");
    }

    @Override
    public @NotNull Object getSaveObject() {
        throw new UnsupportedOperationException("Saving is not supported for ShopConfigManager");
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        throw new UnsupportedOperationException("Loading method is already overridden");
    }
}
