package gg.mylittleplanet.skyblock.planet.skills;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataFilesMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.Arrays;

public class PlanetSkillManager extends SavingDataFilesMapManager<PlanetSkillType, PlanetSkillConfig> {


    public PlanetSkillManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/skills"),
                Arrays.stream(PlanetSkillType.values()).map(type -> type.name().toLowerCase() + ".json").toList(),
                true
        );
    }

    @Override
    public @NotNull PlanetSkillConfig get(@NotNull PlanetSkillType key) {
        return this.getOrThrow(key, () -> new IllegalStateException("Planet skill config not found for key: " + key.name()));
    }

    @Override
    public @NotNull String getKeyToFileName(@NotNull PlanetSkillType key) {
        return key.name().toLowerCase();
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String key) {
        return PlanetSkillConfig.class;
    }

    @Override
    public @NotNull PlanetSkillType getFileNameToKey(@NotNull String fileName) {
        return PlanetSkillType.valueOf(fileName.toUpperCase());
    }
}
