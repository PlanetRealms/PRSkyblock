package com.planetrealms.skyblock.player.pet.skin.socket;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class PetSkinSocketConfigManager extends SavingDataFilesMapManager<String, PetSkinSocketConfig> {

    public PetSkinSocketConfigManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "pet/sockets/"),
                List.of("basic_farming.json"),
                false
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String key) {
        return PetSkinSocketConfig.class;
    }

    @Override
    public @NotNull String getFileNameToKey(@NotNull String fileName) {
        return super.getFileNameToKey(fileName);
    }
}
