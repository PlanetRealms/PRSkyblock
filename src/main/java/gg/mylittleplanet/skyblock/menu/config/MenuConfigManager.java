package gg.mylittleplanet.skyblock.menu.config;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataFilesMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class MenuConfigManager extends SavingDataFilesMapManager<String, MenuConfig> {
    private static final List<String> DEFAULT_FILES = List.of(
            "example.json",
            "planet_creation.json",
            "shops/star_shop.json",
            "shops/xp_shop.json",
            "shops/main_shop.json"
    );

    public MenuConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "custom_menus"),
                DEFAULT_FILES,
                false
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String key) {
        return MenuConfig.class;
    }
}
