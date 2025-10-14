package gg.mylittleplanet.skyblock.requirement.template;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;

public class RequirementTemplateManager extends SavingDataMapManager<String, ActionRequirement> {

    public RequirementTemplateManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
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
