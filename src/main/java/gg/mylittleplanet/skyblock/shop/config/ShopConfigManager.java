package gg.mylittleplanet.skyblock.shop.config;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataFilesMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class ShopConfigManager extends SavingDataFilesMapManager<String, ShopConfig> {
    private static final List<String> DEFAULT_FILES = List.of(
            "star_shop.json",
            "xp_shop.json"
    );
    
    public ShopConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "shops"),
                DEFAULT_FILES,
                false
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String key) {
        return ShopConfig.class;
    }
}
