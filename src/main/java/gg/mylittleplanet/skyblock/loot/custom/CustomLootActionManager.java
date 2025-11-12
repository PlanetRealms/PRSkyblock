package gg.mylittleplanet.skyblock.loot.custom;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.loot.event.LootDropEvent.DropCause;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class CustomLootActionManager extends SavingDataMapManager<DropCause, CustomLootAction> {

    public CustomLootActionManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "loot/actions.json"),
                CustomLootAction[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(CustomLootAction[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final CustomLootAction[] lootTables = (CustomLootAction[]) object;
        Arrays.stream(lootTables).forEach(lootTable -> this.add(lootTable.dropCause(), lootTable));
    }
}
