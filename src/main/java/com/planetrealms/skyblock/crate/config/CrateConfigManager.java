package com.planetrealms.skyblock.crate.config;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.PRSkyblock;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

@NotNullByDefault
public class CrateConfigManager extends SavingDataFilesMapManager<String, CrateConfig> {

    public CrateConfigManager(PRSkyblock plugin, DataSavingManager dataSavingManager, Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson.newBuilder()
                        .setPrettyPrinting()
                        .disableHtmlEscaping()
                        .create(),
                new File(plugin.getDataFolder(), "crates"),
                List.of("pet.json", "frostbound.json", "default.json"),
                false
        );
    }

    @Override
    public boolean loadFilesAction() {
        final File folder = this.getFile();
        if (!folder.exists() && !folder.mkdirs())
            return false;

        for (final String name : List.of("pet.json", "frostbound.json", "default.json")) {
            final File file = new File(folder, name);
            if (!file.exists())
                this.getFileLoader().loadSingleFile(file);
        }

        return super.loadFilesAction();
    }

    @Override
    public Type getTypeFromFileName(String key) {
        return CrateConfig.class;
    }

    public boolean saveLocations(CrateConfig crate, List<LocationData> locations) {
        final List<LocationData> previous = List.copyOf(crate.getLocations());
        crate.replaceLocations(locations);

        if (this.saveAction(crate.getId()))
            return true;

        crate.replaceLocations(previous);
        return false;
    }

    public boolean setRewardItems(CrateConfig crate, CrateReward reward, ItemStack[] contents) {
        final ItemStack[] previous = reward.getItems();
        reward.setItems(
                Arrays.stream(contents)
                        .filter(item -> item != null && !item.isEmpty())
                        .map(ItemStack::clone)
                        .toArray(ItemStack[]::new)
        );

        if (this.saveAction(crate.getId()))
            return true;

        reward.setItems(previous);
        return false;
    }
}
