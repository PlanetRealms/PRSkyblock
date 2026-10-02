package com.planetrealms.skyblock.cmd;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commandapi.CommandAPICommand;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;

// FIXME can probably be moved to proxy?
public class CommandForwardsManager extends SavingDataMapManager<String, String> {

    public CommandForwardsManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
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
