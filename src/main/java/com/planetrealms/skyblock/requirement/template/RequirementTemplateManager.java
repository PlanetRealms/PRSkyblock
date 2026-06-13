package com.planetrealms.skyblock.requirement.template;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;

public class RequirementTemplateManager extends SavingDataMapManager<String, ActionRequirement> {

    public RequirementTemplateManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "requirements/templates.json"),
                new TypeToken<Map<String, ActionRequirement>>() {}.getType(),
                false
        );
    }
}
