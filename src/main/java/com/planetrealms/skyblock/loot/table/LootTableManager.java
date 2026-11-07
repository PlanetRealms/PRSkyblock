package com.planetrealms.skyblock.loot.table;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

@NotNullByDefault
public class LootTableManager extends SavingDataFilesMapManager<String, LootTable> {

    public LootTableManager(PRSkyblock plugin, DataSavingManager dataSavingManager, Gson gson) {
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
    public Type getTypeFromFileName(String s) {
        return LootTable.class;
    }
}
