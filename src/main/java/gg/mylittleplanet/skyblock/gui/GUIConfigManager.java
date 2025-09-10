package gg.mylittleplanet.skyblock.gui;

import com.google.gson.Gson;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.data.SavingDataFilesMapManager;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.List;

public class GUIConfigManager extends SavingDataFilesMapManager<String, GUIConfig> {
    private static final List<String> DEFAULT_FILES = List.of(
            "player_homes.json",
            "home_manage.json",
            "planet_member_settings.json",
            "planet_members.json",
            "player_vault_list.json",
            "planet_settings.json",
            "planet_upgrades.json",
            "planet_history.json",
            "planet_history_skill.json",
            "pet_egg.json",
            "player_pet_manage.json",
            "player_pet_slots.json",
            "planet_points.json"
    );

    public GUIConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin,
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "guis"),
                GUIConfig.class,
                DEFAULT_FILES,
                true
        );
    }
}
