package gg.mylittleplanet.skyblock.loot;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class LootTableManager extends SavingDataMapManager<String, LootTable> {

    public LootTableManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "loot/tables.json"),
                LootTable[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(LootTable[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final LootTable[] lootTables = (LootTable[]) object;
        Arrays.stream(lootTables).forEach(lootTable -> this.add(lootTable.id(), lootTable));
    }
}
