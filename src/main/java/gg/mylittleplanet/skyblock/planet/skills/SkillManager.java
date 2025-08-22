package gg.mylittleplanet.skyblock.planet.skills;

import com.google.gson.Gson;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.data.SavingDataMapManager;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.util.logging.Level;

public class SkillManager extends SavingDataMapManager<SkillType, SkillConfig> {


    public SkillManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin,
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/skills"),
                SkillConfig.class
        );
    }

    @Override
    public boolean loadAction(boolean createDefault) {
        final File folder = this.getFile();
        if (!folder.exists()) {
            folder.mkdirs();
        }

        for (SkillType skillType : SkillType.values()) {
            final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(folder, skillType.name().toLowerCase() + ".json"));
            try {
                try (FileReader reader = new FileReader(file)) {
                    final SkillConfig config = this.getGson().fromJson(reader, SkillConfig.class);
                    if (config == null) continue;
                    this.add(skillType, config);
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
