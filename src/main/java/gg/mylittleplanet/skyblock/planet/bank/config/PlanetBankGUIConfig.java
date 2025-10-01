package gg.mylittleplanet.skyblock.planet.bank.config;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

public record PlanetBankGUIConfig(
        @NotNull String title,
        @NotNull ConfigItemBuilder depositButton,
        int depositButtonSlot,
        @NotNull ConfigItemBuilder withdrawButton,
        int withdrawButtonSlot,
        // FIXME add current bank limit placeholder
        @NotNull ConfigItemBuilder infoButton,
        int infoButtonSlot
) {
}
