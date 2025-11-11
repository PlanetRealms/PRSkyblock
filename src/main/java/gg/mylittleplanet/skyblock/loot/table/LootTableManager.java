package gg.mylittleplanet.skyblock.loot.table;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataFilesMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class LootTableManager extends SavingDataFilesMapManager<String, LootTable> {

    public LootTableManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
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
