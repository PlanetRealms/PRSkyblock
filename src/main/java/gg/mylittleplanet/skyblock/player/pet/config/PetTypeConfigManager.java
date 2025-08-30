package gg.mylittleplanet.skyblock.player.pet.config;

import com.google.gson.Gson;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.data.SavingDataFilesMapManager;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.List;

// FIXME continue with this
public class PetTypeConfigManager extends SavingDataFilesMapManager<String, PetTypeConfig> {

    public PetTypeConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin,
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "pet/types"),
                PetTypeConfig.class,
                List.of("alien.json")
        );
    }
}
