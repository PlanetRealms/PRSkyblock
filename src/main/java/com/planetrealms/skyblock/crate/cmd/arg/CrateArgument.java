package com.planetrealms.skyblock.crate.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import org.jetbrains.annotations.NotNullByDefault;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class CrateArgument extends CustomArgument<CrateConfig, String> {

    public CrateArgument() {
        super(
                new StringArgument("crate"),
                info -> INSTANCE.getCrateConfigManager().getOrThrow(
                        info.input(),
                        () -> CustomArgumentException.fromAdventureComponent(
                                ColorUtils.color("<red>Unknown crate: " + info.input())
                        )
                )
        );

        this.replaceSuggestions(
                ArgumentSuggestions.stringCollection(info -> INSTANCE.getCrateConfigManager().getKeys())
        );
    }
}
