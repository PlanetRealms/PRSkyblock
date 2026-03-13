package gg.mylittleplanet.skyblock.player.pet.shard;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataFilesMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class PetShardConfigManager extends SavingDataFilesMapManager<String, PetShardConfig> {

    public PetShardConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "pet/shards/"),
                List.of("basic.json"),
                false
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String key) {
        return PetShardConfig.class;
    }

    @Override
    public @NotNull String getFileNameToKey(@NotNull String fileName) {
        return super.getFileNameToKey(fileName);
    }
}
