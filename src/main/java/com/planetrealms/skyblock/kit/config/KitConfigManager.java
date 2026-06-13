package com.planetrealms.skyblock.kit.config;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class KitConfigManager extends SavingDataFilesMapManager<String, KitConfig> {
    private static final List<String> DEFAULT_FILES = List.of(
            "default.json"
    );
    
    public KitConfigManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson.newBuilder().setPrettyPrinting().create(),
                new File(plugin.getDataFolder(), "kits"),
                DEFAULT_FILES,
                false
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String key) {
        return KitConfig.class;
    }
}
