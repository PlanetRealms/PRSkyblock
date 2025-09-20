package gg.mylittleplanet.skyblock.cmd;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;

public class CommandForwardsManager extends SavingDataMapManager<String, String> {

    public CommandForwardsManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "command_forwards.json"),
                new TypeToken<Map<String, String>>() {
                }.getType(),
                false
        );
    }

    @Override
    public boolean loadAction(boolean createDefault) {
        final boolean load = super.loadAction(createDefault);
        if (load) {
            this.getMap().forEach((key, value) ->
                    new CommandAPICommand(key)
                            .executesPlayer((sender, args) -> {
                                sender.performCommand(value);
                            })
                            .register()
            );
        }
        return load;
    }
}
