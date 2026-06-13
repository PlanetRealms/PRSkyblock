package com.planetrealms.skyblock.loot.custom;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.loot.event.LootDropEvent.DropCause;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class CustomLootActionManager extends SavingDataMapManager<DropCause, CustomLootAction> {

    public CustomLootActionManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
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
