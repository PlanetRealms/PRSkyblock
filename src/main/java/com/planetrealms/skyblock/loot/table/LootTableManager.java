package com.planetrealms.skyblock.loot.table;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class LootTableManager extends SavingDataFilesMapManager<String, LootTable> {

    public LootTableManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "loot/tables"),
                List.of("cobblestone.json", "lucky_block.json"),
                false
        );
    }


    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String s) {
        return LootTable.class;
    }
}
