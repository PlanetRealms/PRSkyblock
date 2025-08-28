package gg.mylittleplanet.skyblock.gui;

import com.google.gson.Gson;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.data.SavingDataMapManager;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.util.List;
import java.util.logging.Level;

public class InventoryConfigManager extends SavingDataMapManager<String, InventoryConfig> {
    private static final List<String> DEFAULT_FILES = List.of(
            "player_homes.json",
            "home_manage.json",
            "planet_member_settings.json",
            "planet_members.json",
            "player_vault_list.json",
            "planet_settings.json",
            "planet_upgrades.json",
            "planet_history.json",
            "planet_history_skill.json"
    );

    public InventoryConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin,
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "guis"),
                InventoryConfig.class
        );
    }

    @Override
    public boolean loadAction(boolean createDefault) {
        final File folder = this.getFile();
        if (!folder.exists())
            folder.mkdirs();

        if (createDefault)
            DEFAULT_FILES.forEach(fileName ->
                    FileLoader.loadSingleFile(this.getPlugin(), new File(folder, fileName))
            );



        // only json files
        final File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return true;

        for (File file : files) {
            try {
                final String name = file.getName().replace(".json", "");
                try (FileReader reader = new FileReader(file)) {
                    final InventoryConfig config = this.getGson().fromJson(reader, InventoryConfig.class);
                    if (config == null) continue;
                    this.add(name, config);
                }
            } catch (Exception e) {
                this.getPlugin().getLogger().log(Level.SEVERE, "Failed to load " + file.getPath(), e);
            }
        }

        return true;
    }

    @Override
    public boolean saveAction() {
        throw new UnsupportedOperationException("Saving is not supported for InventoryConfigManager");
    }

    @Override
    public @NotNull Object getSaveObject() {
        throw new UnsupportedOperationException("Saving is not supported for InventoryConfigManager");
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        throw new UnsupportedOperationException("Loading method is already overridden");
    }
}
