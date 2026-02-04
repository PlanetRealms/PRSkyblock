package gg.mylittleplanet.skyblock.cmd.custom;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataFilesMapManager;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

public class CustomCommandManager extends SavingDataFilesMapManager<String, CustomCommandData> {
    private static final Set<String> DEFAULT_FILES = Set.of(
            "discord.json",
            "store.json",
            "shop.json",
            "starshop.json",
            "xpshop.json"
    );

    public CustomCommandManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "custom_commands"),
                DEFAULT_FILES,
                true
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String key) {
        return CustomCommandData.class;
    }

    @Override
    public void reload() {
       DEBUG_LOGGER.error(DebugSourceImpl.UNKNOWN, "Command reloading is not recommended. This operation is disabled.");
    }

    @Override
    public boolean loadFilesAction() {
        final boolean result = super.loadFilesAction();
        if (result)
            this.getValues().forEach(commandData -> new CustomCommand(commandData).register());

        return result;
    }
}
