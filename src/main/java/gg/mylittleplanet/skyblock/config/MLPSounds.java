package gg.mylittleplanet.skyblock.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;

public class MLPSounds extends SavingDataMapManager<String, ConfigSound> {

    public MLPSounds(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "sounds.json"),
                new TypeToken<Map<String, ConfigSound>>() {}.getType(),
                true
        );
    }

    @Override
    public @NotNull ConfigSound get(@NotNull String key) {
        return super.getOrThrow(key, () -> new NullPointerException("Sound with key " + key + " not found"));
    }
}
