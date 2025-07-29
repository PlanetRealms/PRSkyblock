package gg.mylittleplanet.skyblock.planet.bin;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Represents the configuration for the planet's bin.
 */
@Getter
@RequiredArgsConstructor
public final class PlanetBinConfig {
    private final float yLevel;
    private final int itemExpiryMillis;
    private final @NotNull DateTimeFormatter expirationFormatter;
    private final @NotNull GUI gui;

    public record GUI(
            @NotNull String title,
            @NotNull List<String> binItemAppendLore,
            @NotNull ConfigItemBuilder clearBinButton,
            @NotNull ConfigItemBuilder nextPageButton,
            @NotNull ConfigItemBuilder previousPageButton
    ) {
    }
}
