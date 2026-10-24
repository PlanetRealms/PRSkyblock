package com.planetrealms.skyblock.kit.config;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class KitConfigManager extends SavingDataMapManager<String, KitConfig> {

    public KitConfigManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson.newBuilder()
                        .setPrettyPrinting()
                        .disableHtmlEscaping()
                        .create(),
                new File(plugin.getDataFolder(), "player/kits.json"),
                KitConfig[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(KitConfig[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final KitConfig[] kitConfigs = (KitConfig[]) object;
        Arrays.stream(kitConfigs).forEach(kitConfig -> this.add(kitConfig.getId(), kitConfig));
    }

    public void setKitContents(@NotNull String kitId, @NotNull ItemStack @NotNull [] contents) {
        final KitConfig kitConfig = this.get(kitId);
        kitConfig.setItems(contents);
        this.saveAction();
    }
}
