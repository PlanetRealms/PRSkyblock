package gg.mylittleplanet.skyblock.planet.skills;

import com.google.gson.Gson;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.data.SavingDataFilesMapManager;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class SkillManager extends SavingDataFilesMapManager<SkillType, SkillConfig> {


    public SkillManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin,
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/skills"),
                SkillConfig.class,
                Arrays.stream(SkillType.values()).map(type -> type.name().toLowerCase() + ".json").toList(),
                true
        );
    }

    @Override
    public @NotNull String getKeyToFileName(@NotNull SkillType key) {
        return key.name().toLowerCase();
    }

    @Override
    public @NotNull SkillType getFileNameToKey(@NotNull String fileName) {
        return SkillType.valueOf(fileName.toUpperCase());
    }
}
