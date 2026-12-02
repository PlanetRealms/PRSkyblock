package com.planetrealms.skyblock.crate.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNullByDefault;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class CrateArgument extends DataMapArgument<CrateConfig> {

    public CrateArgument() {
        super("crate", INSTANCE.getCrateConfigManager());
    }

    @Override
    protected Component getInvalidMessage(String input) {
        return ColorUtils.color("<red>Unknown crate: " + input);
    }
}
