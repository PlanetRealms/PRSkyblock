package com.planetrealms.skyblock.player.pet.skin;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class PetSkinManager extends SavingDataFilesMapManager<String, PetSkin> {

    public PetSkinManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "pet/skins"),
                List.of("fisherman.json", "farmer.json", "miner.json", "slayer.json"),
                false
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String s) {
        return PetSkin.class;
    }
}
