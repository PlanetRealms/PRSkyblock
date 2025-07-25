package gg.mylittleplanet.skyblock.planet.bin;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Represents the configuration for the planet's bin.
 */
// FIXME still will need an adapter and update the config as well
@Getter
public final class PlanetBinConfig {
    private final float yLevel;
    private final int itemExpiryMillis;
    private final @NotNull String expiryTimeFormat;
    private final @NotNull DateTimeFormatter expirationFormatter;
    private final @NotNull GUI gui;

    public PlanetBinConfig(
            float yLevel,
            int itemExpiryMillis,
            @NotNull String expiryTimeFormat,
            @NotNull GUI gui
    ) {
        this.yLevel = yLevel;
        this.itemExpiryMillis = itemExpiryMillis;
        this.expiryTimeFormat = expiryTimeFormat;
        this.expirationFormatter = DateTimeFormatter.ofPattern(expiryTimeFormat);
        this.gui = gui;
    }


    public record GUI(
            @NotNull String title,
            @NotNull List<String> binItemAppendLore,
            @NotNull ConfigItemBuilder clearBinButton
    ) {
    }
}
