package gg.mylittleplanet.skyblock.player.pet.skin;

import com.google.gson.Gson;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.data.DataSavingManager;
import gg.mylittleplanet.toolkit.data.SavingDataFilesMapManager;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class PetSkinManager extends SavingDataFilesMapManager<String, PetSkin> {

    public PetSkinManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin,
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "pet/skins"),
                List.of("test_skin.json"),
                false
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String s) {
        return PetSkin.class;
    }
}
